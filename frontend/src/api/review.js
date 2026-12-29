import request from './request'

export function getProductReviews(productId, params) {
  return request.get(`/products/${productId}/reviews`, { params })
}

export function createReview(productId, data) {
  return request.post(`/products/${productId}/reviews`, data)
}
