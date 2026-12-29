import request from './request'

export function getSellerProducts()  { return request.get('/seller/products') }
export function createProduct(data)  { return request.post('/seller/products', data) }
export function updateProduct(id, data) { return request.put(`/seller/products/${id}`, data) }
export function toggleProductStatus(id, status) {
  return request.put(`/seller/products/${id}/status`, { status })
}
export function getSellerOrders() { return request.get('/seller/orders') }
