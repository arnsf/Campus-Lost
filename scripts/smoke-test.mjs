/**
 * Campus Lost 接口冒烟测试脚本
 * 运行前提：后端已启动（默认 http://localhost:8080），已导入 sql/schema.sql 与 sql/data.sql
 * 运行方式：node scripts/smoke-test.mjs
 * 可选环境变量：BASE_URL=http://localhost:8080
 */
const BASE = process.env.BASE_URL || 'http://localhost:8080'
const TAG = '冒烟' + Date.now().toString(36)

let pass = 0
let fail = 0
const failures = []

async function call(method, path, { token, body } = {}) {
  const headers = {}
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (token) headers.Authorization = `Bearer ${token}`
  const res = await fetch(BASE + path, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body)
  })
  let json = null
  try {
    json = await res.json()
  } catch (e) {
    json = null
  }
  return { http: res.status, body: json }
}

function check(name, cond, detail) {
  if (cond) {
    pass += 1
    console.log(`  PASS  ${name}`)
  } else {
    fail += 1
    failures.push(name)
    console.log(`  FAIL  ${name}${detail ? ' -> ' + detail : ''}`)
  }
}

const codeOf = (r) => r.body?.code
const dataOf = (r) => r.body?.data

async function login(username, password) {
  const r = await call('POST', '/api/auth/login', { body: { username, password } })
  return r
}

async function main() {
  console.log(`\n== 目标后端: ${BASE} ==\n`)

  console.log('[1] 基础与鉴权')
  const list0 = await call('GET', '/api/items?page=1&size=1')
  check('未登录可浏览列表', codeOf(list0) === 200 && Array.isArray(dataOf(list0)?.records))
  const noAuth = await call('POST', '/api/items', { body: { type: 1, title: 'x', categoryId: 1, location: 'x' } })
  check('未登录发布返回 401', noAuth.http === 401 || codeOf(noAuth) === 401)
  const badLogin = await login('zhangsan', 'wrong-password')
  check('错误密码登录被拒绝', codeOf(badLogin) === 401)
  const emptyLogin = await call('POST', '/api/auth/login', { body: { username: '', password: '' } })
  check('空用户名登录触发校验', codeOf(emptyLogin) === 400, JSON.stringify(emptyLogin.body))

  const zs = await login('zhangsan', '123456')
  const ls = await login('lisi', '123456')
  const admin = await login('admin', 'admin123')
  check('zhangsan 登录成功', codeOf(zs) === 200 && dataOf(zs)?.user?.role === 'user')
  check('lisi 登录成功', codeOf(ls) === 200 && dataOf(ls)?.user?.role === 'user')
  check('admin 登录成功且角色为 admin', codeOf(admin) === 200 && dataOf(admin)?.user?.role === 'admin')
  if (codeOf(zs) !== 200 || codeOf(ls) !== 200 || codeOf(admin) !== 200) {
    console.log('\n登录失败，终止测试。')
    process.exit(1)
  }
  const tZs = dataOf(zs).token
  const tLs = dataOf(ls).token
  const tAdmin = dataOf(admin).token

  const me = await call('GET', '/api/auth/me', { token: tZs })
  check('/auth/me 返回当前用户', codeOf(me) === 200 && dataOf(me)?.username === 'zhangsan')
  const meNo = await call('GET', '/api/auth/me')
  check('/auth/me 未登录返回 401', meNo.http === 401 || codeOf(meNo) === 401)
  const meBad = await call('GET', '/api/auth/me', { token: 'invalid.token.value' })
  check('无效 token 返回 401', meBad.http === 401 || codeOf(meBad) === 401)

  console.log('\n[2] 发布校验')
  const badTitle = await call('POST', '/api/items', {
    token: tZs,
    body: { type: 1, title: '', categoryId: 1, location: '图书馆' }
  })
  check('空标题被校验拦截', codeOf(badTitle) === 400, JSON.stringify(badTitle.body))
  const badType = await call('POST', '/api/items', {
    token: tZs,
    body: { type: 3, title: '类型非法', categoryId: 1, location: '图书馆' }
  })
  check('非法类型被校验拦截', codeOf(badType) === 400)
  const badCat = await call('POST', '/api/items', {
    token: tZs,
    body: { type: 1, title: '分类不存在', categoryId: 999, location: '图书馆' }
  })
  check('不存在的分类被拦截', codeOf(badCat) === 400, JSON.stringify(badCat.body))

  console.log('\n[3] 发布与查询')
  const itemA = await call('POST', '/api/items', {
    token: tZs,
    body: {
      type: 1,
      title: `${TAG} 丢失黑色耳机`,
      description: '在图书馆三楼自习室丢失，耳机盒有划痕',
      categoryId: 3,
      location: '图书馆三楼',
      eventTime: '2026-12-22T10:30:00',
      contact: 'wx: zhangsan'
    }
  })
  check('zhangsan 发布失物成功', codeOf(itemA) === 200 && !!dataOf(itemA)?.id, JSON.stringify(itemA.body))
  const idA = dataOf(itemA)?.id
  check('发布后返回分类名与发布者名', dataOf(itemA)?.categoryName === '电子设备' && dataOf(itemA)?.publisherName === '张三')
  check('发布后初始状态为待认领(0)', dataOf(itemA)?.status === 0)

  const itemB = await call('POST', '/api/items', {
    token: tLs,
    body: {
      type: 2,
      title: `${TAG} 捡到校园卡`,
      description: '在食堂门口捡到',
      categoryId: 1,
      location: '第一食堂',
      eventTime: '2026-12-23T08:00:00',
      contact: 'tel: 13800000000'
    }
  })
  check('lisi 发布招领成功', codeOf(itemB) === 200 && !!dataOf(itemB)?.id)
  const idB = dataOf(itemB)?.id

  const search = await call('GET', `/api/items?keyword=${encodeURIComponent(TAG)}&page=1&size=10`)
  check('关键词搜索命中 2 条', codeOf(search) === 200 && dataOf(search)?.total === 2, JSON.stringify(dataOf(search)?.total))
  const searchType = await call('GET', `/api/items?keyword=${encodeURIComponent(TAG)}&type=2&page=1&size=10`)
  check('按类型=招领筛选只剩 1 条', dataOf(searchType)?.total === 1 && dataOf(searchType)?.records?.[0]?.id === idB)
  const searchCat = await call('GET', `/api/items?keyword=${encodeURIComponent(TAG)}&categoryId=3&page=1&size=10`)
  check('按分类=电子设备筛选命中失物', dataOf(searchCat)?.total === 1 && dataOf(searchCat)?.records?.[0]?.id === idA)
  const pageLimit = await call('GET', `/api/items?keyword=${encodeURIComponent(TAG)}&page=1&size=1`)
  check('分页 size=1 生效', dataOf(pageLimit)?.records?.length === 1 && dataOf(pageLimit)?.size === 1)
  const bigSize = await call('GET', '/api/items?page=1&size=1000')
  check('size 超过上限被限制为 100', dataOf(bigSize)?.size === 100, JSON.stringify(dataOf(bigSize)?.size))

  console.log('\n[4] 详情与权限')
  const detailA = await call('GET', `/api/items/${idA}`, { token: tLs })
  check('详情返回完整字段', codeOf(detailA) === 200 && dataOf(detailA)?.title?.includes(TAG) && dataOf(detailA)?.images?.length === 0 && Array.isArray(dataOf(detailA)?.comments))
  check('详情返回发布者与分类名', dataOf(detailA)?.publisherName === '张三' && dataOf(detailA)?.categoryName === '电子设备')

  const notFound = await call('GET', '/api/items/999999')
  check('查询不存在的信息返回 404', codeOf(notFound) === 404, JSON.stringify(notFound.body))

  const updByOther = await call('PUT', `/api/items/${idA}`, {
    token: tLs,
    body: { type: 1, title: '越权修改', categoryId: 3, location: 'x' }
  })
  check('非发布者修改被拒绝(403)', codeOf(updByOther) === 403, JSON.stringify(updByOther.body))
  const delByOther = await call('DELETE', `/api/items/${idA}`, { token: tLs })
  check('非发布者删除被拒绝(403)', codeOf(delByOther) === 403, JSON.stringify(delByOther.body))
  const delAnon = await call('DELETE', `/api/items/${idA}`)
  check('未登录删除返回 401', delAnon.http === 401 || codeOf(delAnon) === 401)

  const updByAdmin = await call('PUT', `/api/items/${idA}`, {
    token: tAdmin,
    body: {
      type: 1,
      title: `${TAG} 丢失黑色耳机（管理员补充）`,
      description: '管理员协助补充描述',
      categoryId: 3,
      location: '图书馆三楼',
      eventTime: '2026-12-22T10:30:00',
      contact: 'wx: zhangsan'
    }
  })
  check('管理员可修改他人信息', codeOf(updByAdmin) === 200 && dataOf(updByAdmin)?.title?.includes('管理员补充'), JSON.stringify(updByAdmin.body))

  console.log('\n[5] 认领申请与审核')
  const selfClaim = await call('POST', `/api/items/${idA}/claims`, {
    token: tZs,
    body: { reason: '自己认领自己' }
  })
  check('不能认领自己发布的信息(400)', codeOf(selfClaim) === 400, JSON.stringify(selfClaim.body))

  const claimA = await call('POST', `/api/items/${idA}/claims`, {
    token: tLs,
    body: { reason: '耳机盒有划痕，是我的，可提供购买记录' }
  })
  check('lisi 提交认领申请成功', codeOf(claimA) === 200 && dataOf(claimA)?.status === 0, JSON.stringify(claimA.body))
  const claimAId = dataOf(claimA)?.id
  check('申请记录返回申请人昵称', dataOf(claimA)?.claimUserName === '李四')

  const dupClaim = await call('POST', `/api/items/${idA}/claims`, {
    token: tLs,
    body: { reason: '重复提交' }
  })
  check('重复提交认领返回 1002', codeOf(dupClaim) === 1002, JSON.stringify(dupClaim.body))

  const claimsOwner = await call('GET', `/api/items/${idA}/claims`, { token: tZs })
  check('发布者可查看认领列表', codeOf(claimsOwner) === 200 && dataOf(claimsOwner)?.length === 1)
  const claimsOther = await call('GET', `/api/items/${idA}/claims`, { token: tLs })
  check('非发布者查看认领列表被拒绝(403)', codeOf(claimsOther) === 403, JSON.stringify(claimsOther.body))
  const claimsAdmin = await call('GET', `/api/items/${idA}/claims`, { token: tAdmin })
  check('管理员可查看认领列表', codeOf(claimsAdmin) === 200)

  const myLs = await call('GET', '/api/claims/my', { token: tLs })
  check('lisi 的我的认领包含该申请', codeOf(myLs) === 200 && dataOf(myLs)?.some((c) => c.id === claimAId && c.itemTitle?.includes(TAG)))
  const myZs = await call('GET', '/api/claims/my', { token: tZs })
  check('zhangsan 的我的认领不含该申请', codeOf(myZs) === 200 && !dataOf(myZs)?.some((c) => c.id === claimAId))

  const auditByLs = await call('PUT', `/api/claims/${claimAId}/audit`, { token: tLs, body: { status: 1 } })
  check('非发布者审核被拒绝(403)', codeOf(auditByLs) === 403, JSON.stringify(auditByLs.body))

  const rejectA = await call('PUT', `/api/claims/${claimAId}/audit`, { token: tZs, body: { status: 2 } })
  check('发布者拒绝申请成功', codeOf(rejectA) === 200 && dataOf(rejectA)?.status === 2 && dataOf(rejectA)?.rejectReason === '审核未通过', JSON.stringify(dataOf(rejectA)))
  check('拒绝后审核人信息正确', dataOf(rejectA)?.auditUserName === '张三')

  const reapply = await call('POST', `/api/items/${idA}/claims`, {
    token: tLs,
    body: { reason: '补充：有购买记录与序列号' }
  })
  check('被拒后可补充理由重新申请', codeOf(reapply) === 200 && dataOf(reapply)?.status === 0 && dataOf(reapply)?.id === claimAId, JSON.stringify(dataOf(reapply)))
  check('重新申请清空上次拒绝原因', dataOf(reapply)?.rejectReason === null && dataOf(reapply)?.reason?.includes('序列号'))

  const passA = await call('PUT', `/api/claims/${claimAId}/audit`, { token: tZs, body: { status: 1 } })
  check('发布者通过认领申请', codeOf(passA) === 200 && dataOf(passA)?.status === 1, JSON.stringify(passA.body))
  const detailAfterPass = await call('GET', `/api/items/${idA}`)
  check('通过后物品状态变为已认领(1)', dataOf(detailAfterPass)?.status === 1)

  const reAudit = await call('PUT', `/api/claims/${claimAId}/audit`, { token: tZs, body: { status: 1 } })
  check('已审核的申请不能重复审核', codeOf(reAudit) === 400, JSON.stringify(reAudit.body))
  const claimClosed = await call('POST', `/api/items/${idA}/claims`, { token: tAdmin, body: { reason: '物品已认领' } })
  check('已认领物品不可再申请(1003)', codeOf(claimClosed) === 1003, JSON.stringify(claimClosed.body))

  console.log('\n[6] 多人申请：通过一人自动拒绝其余')
  const itemC = await call('POST', '/api/items', {
    token: tZs,
    body: { type: 2, title: `${TAG} 捡到钥匙串`, description: '带蓝色挂绳', categoryId: 2, location: '篮球场', contact: 'qq: 123456' }
  })
  const idC = dataOf(itemC)?.id
  check('zhangsan 发布招领 C 成功', codeOf(itemC) === 200 && !!idC)
  const cLs = await call('POST', `/api/items/${idC}/claims`, { token: tLs, body: { reason: 'lisi 的钥匙' } })
  const cAdmin = await call('POST', `/api/items/${idC}/claims`, { token: tAdmin, body: { reason: 'admin 的钥匙' } })
  check('lisi 与 admin 均申请成功', codeOf(cLs) === 200 && codeOf(cAdmin) === 200)
  const passC = await call('PUT', `/api/claims/${dataOf(cLs)?.id}/audit`, { token: tZs, body: { status: 1 } })
  check('通过 lisi 的申请', codeOf(passC) === 200 && dataOf(passC)?.status === 1)
  const claimsC = await call('GET', `/api/items/${idC}/claims`, { token: tZs })
  const adminClaim = dataOf(claimsC)?.find((c) => c.id === dataOf(cAdmin)?.id)
  check('其余待审核申请被自动拒绝', adminClaim?.status === 2 && adminClaim?.rejectReason === '该物品已被他人认领', JSON.stringify(adminClaim))

  console.log('\n[7] 修改与删除')
  const updB = await call('PUT', `/api/items/${idB}`, {
    token: tLs,
    body: { type: 2, title: `${TAG} 捡到校园卡（已更正）`, description: '更正描述', categoryId: 1, location: '第二食堂', contact: 'tel: 13900000000' }
  })
  check('发布者修改自己的信息成功', codeOf(updB) === 200 && dataOf(updB)?.title?.includes('已更正') && dataOf(updB)?.location === '第二食堂')
  const delB = await call('DELETE', `/api/items/${idB}`, { token: tLs })
  check('发布者删除自己的信息成功', codeOf(delB) === 200)
  const detailB = await call('GET', `/api/items/${idB}`)
  check('删除后详情返回 404', codeOf(detailB) === 404, JSON.stringify(detailB.body))
  const searchAfterDel = await call('GET', `/api/items?keyword=${encodeURIComponent(TAG)}&page=1&size=10`)
  check('删除后列表不再出现', dataOf(searchAfterDel)?.total === 2, JSON.stringify(dataOf(searchAfterDel)?.total))

  // 清理本次生成的测试数据（A、C）
  await call('DELETE', `/api/items/${idA}`, { token: tZs })
  await call('DELETE', `/api/items/${idC}`, { token: tZs })

  console.log(`\n===== 结果: ${pass} 通过, ${fail} 失败 =====`)
  if (fail > 0) {
    console.log('失败项:')
    failures.forEach((f) => console.log(' - ' + f))
    process.exit(1)
  }
}

main().catch((e) => {
  console.error('\n测试运行异常:', e)
  process.exit(1)
})
