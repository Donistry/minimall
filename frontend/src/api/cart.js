import request from './request'

export function getCart()           { return request.get('/cart') }
export function addToCart(data)     { return request.post('/cart', data) }
export function updateQuantity(id, quantity) { return request.put(`/cart/${id}/quantity`, { quantity }) }
export function updateChecked(id, checked)   { return request.put(`/cart/${id}/checked`, { checked }) }
export function checkAll(checked)   { return request.put('/cart/check-all', { checked }) }
export function deleteCartItem(id)  { return request.delete(`/cart/${id}`) }
