import request from '@/utils/request'

// 查询公司展示项列表
export function listCompany(query) {
  return request({
    url: '/cms/company/list',
    method: 'get',
    params: query
  })
}

// 查询公司展示项详情
export function getCompany(itemId) {
  return request({
    url: '/cms/company/' + itemId,
    method: 'get'
  })
}

// 新增公司展示项
export function addCompany(data) {
  return request({
    url: '/cms/company',
    method: 'post',
    data: data
  })
}

// 修改公司展示项
export function updateCompany(data) {
  return request({
    url: '/cms/company',
    method: 'put',
    data: data
  })
}

// 删除公司展示项
export function delCompany(itemId) {
  return request({
    url: '/cms/company/' + itemId,
    method: 'delete'
  })
}
