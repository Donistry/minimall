import request from './request'

export function getCategories()  { return request.get('/categories') }
export function getProducts(params) { return request.get('/products', { params }) }
export function getProduct(id)   { return request.get(`/products/${id}`) }
