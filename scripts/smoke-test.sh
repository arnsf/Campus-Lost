#!/usr/bin/env bash
# ============================================================
# Campus Lost 后端端到端冒烟测试
#
# 用途：一条命令验证后端全部核心链路（认证 → 发布 → 搜索 → 认领 → 审核
#      → 关闭 → 统计 → 权限），前后端联调前先跑一遍，确保接口契约对得上。
#
# 用法：
#   bash scripts/smoke-test.sh                      # 使用默认演示账号
#   BASE_URL=http://localhost:9090 bash scripts/smoke-test.sh
#
# 账号口令通过环境变量传入，默认取 sql/data.sql 里的演示账号：
#   SMOKE_USER=用户登录名  SMOKE_USER_PASSWORD=用户密码
#   SMOKE_ADMIN=管理员登录名 SMOKE_ADMIN_PASSWORD=管理员密码
# ============================================================
set -u

BASE_URL="${BASE_URL:-http://localhost:8080}"
SMOKE_USER="${SMOKE_USER:-zhangsan}"
SMOKE_USER_PASSWORD="${SMOKE_USER_PASSWORD:-123456}"
SMOKE_ADMIN="${SMOKE_ADMIN:-admin}"
SMOKE_ADMIN_PASSWORD="${SMOKE_ADMIN_PASSWORD:-admin123}"

PASS=0
FAIL=0

c_ok()   { printf '  \033[32mPASS\033[0m %s\n' "$1"; PASS=$((PASS+1)); }
c_fail() { printf '  \033[31mFAIL\033[0m %s -- %s\n' "$1" "$2"; FAIL=$((FAIL+1)); }

# check <用例名> <期望子串> <实际>
check() {
  if printf '%s' "$3" | grep -q "$2"; then c_ok "$1"; else c_fail "$1" "期望包含 [$2]，实际: $3"; fi
}

# json_get <json> <key>  取第一个匹配 "key":"value" 的 value
json_get() {
  printf '%s' "$1" | sed -n 's/.*"'"$2"'":"\([^"]*\)".*/\1/p' | head -n 1
}

# json_num <json> <key>  取第一个匹配 "key":123 的数字型 value
json_num() {
  printf '%s' "$1" | sed -n 's/.*"'"$2"'":\([0-9][0-9]*\).*/\1/p' | head -n 1
}

req() { # req <method> <url> <token> [body]
  local method="$1" url="$2" token="${3:-}" body="${4:-}"
  if [ -n "$body" ]; then
    curl -s -X "$method" "$BASE_URL$url" -H "Content-Type: application/json" \
         ${token:+-H "Authorization: Bearer $token"} -d "$body"
  else
    curl -s -X "$method" "$BASE_URL$url" \
         ${token:+-H "Authorization: Bearer $token"}
  fi
}

http_code() { # http_code <method> <url> <token> [body]
  local method="$1" url="$2" token="${3:-}" body="${4:-}"
  if [ -n "$body" ]; then
    curl -s -o /dev/null -w '%{http_code}' -X "$method" "$BASE_URL$url" \
      -H "Content-Type: application/json" ${token:+-H "Authorization: Bearer $token"} -d "$body"
  else
    curl -s -o /dev/null -w '%{http_code}' -X "$method" "$BASE_URL$url" \
      ${token:+-H "Authorization: Bearer $token"}
  fi
}

echo "============================================================"
echo " Campus Lost 后端冒烟测试  BASE_URL=$BASE_URL"
echo "============================================================"

# ---------- 1. 健康检查 ----------
echo "[1] 系统"
R=$(req GET /api/health)
check "健康检查返回 UP" '"status":"UP"' "$R"
check "健康检查公开可访问" '"code":200' "$R"

# ---------- 2. 认证 ----------
echo "[2] 认证模块"
R=$(req POST /api/auth/login "" "{\"username\":\"$SMOKE_USER\",\"password\":\"$SMOKE_USER_PASSWORD\"}")
check "普通用户登录成功" '"code":200' "$R"
USER_TOKEN=$(json_get "$R" token)
check "登录返回 token" '"token"' "$R"
check "登录返回 role=user" '"role":"user"' "$R"

R=$(req POST /api/auth/login "" "{\"username\":\"$SMOKE_ADMIN\",\"password\":\"$SMOKE_ADMIN_PASSWORD\"}")
check "管理员登录成功（同一入口自动识别）" '"code":200' "$R"
ADMIN_TOKEN=$(json_get "$R" token)
check "管理员登录返回 role=admin" '"role":"admin"' "$R"

R=$(req POST /api/auth/login "" "{\"username\":\"$SMOKE_USER\",\"password\":\"wrong-password\"}")
check "错误密码返回 401 业务码" '"code":401' "$R"

R=$(req POST /api/auth/register "" "{\"username\":\"smoke_$RANDOM$RANDOM\",\"password\":\"abc123456\",\"nickname\":\"冒烟测试\"}")
check "注册新用户成功" '"code":200' "$R"

CODE=$(http_code GET /api/auth/me "")
check "未携带令牌访问受限接口返回 HTTP 401" "401" "$CODE"

R=$(req GET /api/auth/me "$USER_TOKEN")
check "获取当前用户信息" '"code":200' "$R"

# ---------- 3. 分类 ----------
echo "[3] 分类模块"
R=$(req GET /api/categories)
check "公开分类列表可访问" '"code":200' "$R"
CAT_ID=$(json_num "$R" id)

R=$(req GET /api/categories/all "$USER_TOKEN")
check "普通用户访问管理员分类接口返回 403" '"code":403' "$R"

R=$(req GET /api/categories/all "$ADMIN_TOKEN")
check "管理员可访问全部分类" '"code":200' "$R"

# ---------- 4. 发布 / 搜索 / 详情 ----------
echo "[4] 物品信息模块"
TITLE="冒烟测试物品-$RANDOM"
R=$(req POST /api/items "$USER_TOKEN" "{\"type\":2,\"title\":\"$TITLE\",\"description\":\"冒烟测试用物品\",\"categoryId\":$CAT_ID,\"location\":\"图书馆\",\"contact\":\"13800000000\"}")
check "发布物品信息成功" '"code":200' "$R"
ITEM_ID=$(json_num "$R" id)
check "发布后状态为待认领(0)" '"status":0' "$R"

R=$(curl -s -G "$BASE_URL/api/items" --data-urlencode "keyword=$TITLE")
check "关键词搜索命中" "$TITLE" "$R"
check "分页结构含 total" '"total"' "$R"

R=$(req GET "/api/items/$ITEM_ID" "")
check "物品详情可公开访问" '"code":200' "$R"

R=$(req PUT "/api/items/$ITEM_ID" "$USER_TOKEN" "{\"type\":2,\"title\":\"$TITLE-改\",\"categoryId\":$CAT_ID,\"location\":\"图书馆二楼\"}")
check "发布者修改自己的信息" '"code":200' "$R"

R=$(req POST "/api/items" "$ADMIN_TOKEN" "{\"type\":2,\"title\":\"管理员发布的物品-$RANDOM\",\"categoryId\":$CAT_ID,\"location\":\"体育馆\"}")
check "管理员也可发布信息" '"code":200' "$R"

# ---------- 5. 认领与审核 ----------
echo "[5] 认领与审核模块"
R=$(req POST "/api/items/$ITEM_ID/claims" "$ADMIN_TOKEN" "{\"reason\":\"冒烟测试：包内有校园卡\"}")
check "其他用户提交认领申请成功" '"code":200' "$R"
CLAIM_ID=$(json_num "$R" id)

R=$(req POST "/api/items/$ITEM_ID/claims" "$ADMIN_TOKEN" "{\"reason\":\"重复申请\"}")
check "重复认领被拦截返回 1002" '"code":1002' "$R"

R=$(req GET "/api/items/$ITEM_ID/claims" "$USER_TOKEN")
check "发布者可查看本物品的认领申请" '"code":200' "$R"

R=$(req GET "/api/claims/my" "$ADMIN_TOKEN")
check "可查看我的认领申请" '"code":200' "$R"

R=$(req PUT "/api/claims/$CLAIM_ID/audit" "$ADMIN_TOKEN" '{"status":1}')
check "管理员审核通过" '"code":200' "$R"
R=$(req GET "/api/items/$ITEM_ID" "")
check "审核通过后物品状态变为已认领(1)" '"status":1' "$R"

R=$(req PUT "/api/claims/$CLAIM_ID/audit" "$ADMIN_TOKEN" '{"status":1}')
check "重复审核被拒绝" '"code":400' "$R"

# ---------- 6. 关闭 / 删除 ----------
echo "[6] 关闭与删除"
R=$(req POST /api/items "$USER_TOKEN" "{\"type\":1,\"title\":\"待关闭物品-$RANDOM\",\"categoryId\":$CAT_ID,\"location\":\"食堂\"}")
CLOSE_ID=$(json_num "$R" id)
R=$(req PUT "/api/items/$CLOSE_ID/close" "$USER_TOKEN")
check "发布者关闭自己的信息" '"code":200' "$R"
check "关闭后状态为已关闭(2)" '"status":2' "$R"
R=$(req PUT "/api/items/$CLOSE_ID/close" "$USER_TOKEN")
check "重复关闭被拒绝" '"code":1006' "$R"

R=$(req DELETE "/api/items/$CLOSE_ID" "$USER_TOKEN")
check "发布者删除自己的信息" '"code":200' "$R"

# ---------- 7. 留言 ----------
echo "[7] 留言模块"
R=$(req POST "/api/items/$ITEM_ID/comments" "$ADMIN_TOKEN" '{"content":"冒烟测试留言"}')
check "发表留言成功" '"code":200' "$R"
COMMENT_ID=$(json_num "$R" id)
R=$(req POST "/api/items/$ITEM_ID/comments" "$ADMIN_TOKEN" "{\"content\":\"回复\",\"parentId\":$COMMENT_ID}")
check "回复留言成功" '"code":200' "$R"
R=$(req DELETE "/api/comments/$COMMENT_ID" "$ADMIN_TOKEN")
check "删除自己的留言" '"code":200' "$R"

# ---------- 8. 统计 ----------
echo "[8] 统计模块"
R=$(req GET /api/stats/overview "$USER_TOKEN")
check "普通用户访问统计返回 403" '"code":403' "$R"
R=$(req GET /api/stats/overview "$ADMIN_TOKEN")
check "管理员可访问统计概览" '"code":200' "$R"
check "统计含失物数" '"lostCount"' "$R"
check "统计含认领成功率" '"successRate"' "$R"

# ---------- 9. 接口文档 ----------
echo "[9] 接口文档"
CODE=$(http_code GET /doc.html "")
check "Knife4j 文档页可访问" "200" "$CODE"
CODE=$(http_code GET /v3/api-docs "")
check "OpenAPI JSON 可访问" "200" "$CODE"

# ---------- 10. 图片上传 ----------
echo "[10] 图片上传"
TMP_DIR="$(mktemp -d 2>/dev/null || echo /tmp)"
# 1x1 像素的合法 PNG
printf 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==' \
  | base64 -d > "$TMP_DIR/real.png" 2>/dev/null
# 伪装成 png 的文本文件
printf 'not a real image' > "$TMP_DIR/fake.png"

if [ -s "$TMP_DIR/real.png" ]; then
  R=$(curl -s -X POST "$BASE_URL/api/upload" -H "Authorization: Bearer $USER_TOKEN" \
       -F "file=@$TMP_DIR/real.png;type=image/png")
  check "上传合法 PNG 成功" '"code":200' "$R"
  check "上传结果含可直接访问的 url" '"url":' "$R"
  check "上传结果含落库用相对路径 path" '"path":' "$R"
  check "返回路径以 /upload/ 开头" '/upload/' "$R"
else
  echo "  SKIP  无法生成测试 PNG（base64 不可用）"
fi

R=$(curl -s -X POST "$BASE_URL/api/upload" -H "Authorization: Bearer $USER_TOKEN" \
     -F "file=@$TMP_DIR/fake.png;type=image/png")
check "伪装成图片的文件被拒绝" '"code":400' "$R"

rm -f "$TMP_DIR/real.png" "$TMP_DIR/fake.png" 2>/dev/null
rmdir "$TMP_DIR" 2>/dev/null

# ---------- 汇总 ----------
echo "============================================================"
printf ' 结果: \033[32m通过 %d\033[0m / \033[31m失败 %d\033[0m\n' "$PASS" "$FAIL"
echo "============================================================"
[ "$FAIL" -eq 0 ]
