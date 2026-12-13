const assert = require('assert')

const values = new Map([['stylelab_access_token', 'valid-token'], ['stylelab_user', { id: 'user-1' }]])
let requestResult = { statusCode: 200, data: { code: 0, data: [] } }
let requestFailure = null
let uploadResult = { statusCode: 200, data: JSON.stringify({ code: 0, data: { id: 'image-1' } }) }
let uploadFailure = null

global.wx = {
  getStorageSync(key) { return values.get(key) },
  setStorageSync(key, value) { values.set(key, value) },
  removeStorageSync(key) { values.delete(key) },
  request(options) {
    if (requestFailure) return options.fail(requestFailure)
    options.success(requestResult)
  },
  uploadFile(options) {
    if (uploadFailure) return options.fail(uploadFailure)
    options.success(uploadResult)
  }
}

const api = require('../utils/api-service')

async function run() {
  assert.deepStrictEqual(await api.getTemplates(), [])

  requestResult = { statusCode: 403, data: { code: 403, message: '无权访问' } }
  await assert.rejects(api.getTemplates(), /无权访问/)

  requestResult = { statusCode: 200, data: { code: 500, message: '服务暂不可用' } }
  await assert.rejects(api.getTemplates(), /服务暂不可用/)

  requestFailure = { errMsg: 'request:fail timeout' }
  await assert.rejects(api.getTemplates(), /request:fail timeout/)
  requestFailure = null

  requestResult = { statusCode: 401, data: { code: 401, message: '登录已过期' } }
  await assert.rejects(api.getTemplates(), /请先登录/)
  assert.strictEqual(values.has('stylelab_access_token'), false)
  assert.strictEqual(values.has('stylelab_user'), false)

  uploadResult = { statusCode: 200, data: '<html>bad gateway</html>' }
  await assert.rejects(api.uploadImage('/tmp/image.png', 'content'), /上传响应格式错误/)
  uploadResult = { statusCode: 413, data: JSON.stringify({ code: 413, message: '图片不能超过 10 MB' }) }
  await assert.rejects(api.uploadImage('/tmp/image.png', 'content'), /图片不能超过 10 MB/)
  uploadFailure = { errMsg: 'uploadFile:fail network' }
  await assert.rejects(api.uploadImage('/tmp/image.png', 'content'), /uploadFile:fail network/)

  console.log('api-service error tests passed')
}

run().catch(error => { console.error(error); process.exitCode = 1 })
