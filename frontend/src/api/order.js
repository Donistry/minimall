import request from './request'

export function createOrder(data)       { return request.post('/orders', data) }
export function getOrders(params)       { return request.get('/orders', { params }) }
export function getOrder(id)            { return request.get(`/orders/${id}`) }
export function payOrder(id)            { return request.put(`/orders/${id}/pay`) }
export function receiveOrder(id)        { return request.put(`/orders/${id}/receive`) }
export function cancelOrder(id)         { return request.put(`/orders/${id}/cancel`) }
