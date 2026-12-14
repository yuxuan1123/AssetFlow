import { getRequest, postRequest, putRequest, postBodyRequest, getNoAuthRequest, postNoAuthRequest } from '@/libs/axios';

export const uploadFile = "/zyh/upload/file"
export const drawCodeImage = "/zyh/common/captcha/draw/"
export const getMenuList = "/zyh/permission/getMenuList"


export const login = (params) => {
    return postNoAuthRequest('/login', params)
}
export const userInfo = (params) => {
    return getRequest('/user/info', params)
}
export const regist = (params) => {
    return postNoAuthRequest('/user/regist', params)
}
export const initCaptcha = (params) => {
    return getNoAuthRequest('/common/captcha/init', params)
}
export const ipInfo = (params) => {
    return getRequest('/common/ip/info', params)
}
export const userInfoEdit = (params) => {
    return postRequest('/user/edit', params)
}
export const changePass = (params) => {
    return postRequest('/user/modifyPass', params)
}
export const unlock = (params) => {
    return postRequest('/user/unlock', params)
}
export const getUserListData = (params) => {
    return getRequest('/user/getByCondition', params)
}
export const getMyUserListData = (params) => {
    return getRequest('/myUser/getByPage', params)
}
export const getUserByDepartmentId = (id, params) => {
    return getRequest(`/user/getByDepartmentId/${id}`, params)
}
export const initDepartment = (params) => {
    return getRequest('/department/getByParentId', params)
}
export const loadDepartment = (params) => {
    return getRequest('/department/getByParentId', params)
}
export const addDepartment = (params) => {
    return postRequest('/department/add', params)
}
export const editDepartment = (params) => {
    return postRequest('/department/edit', params)
}
export const deleteDepartment = (params) => {
    return postRequest('/department/delByIds', params)
}
export const searchDepartment = (params) => {
    return getRequest('/department/search', params)
}
export const getDictDataByType = (type, params) => {
    return getRequest(`/dictData/getByType/${type}`, params)
}
export const getSeatMap = (params) => {
    return getRequest('/seatMap/list', params)
}
export const updateSeatInfo = (params) => {
    return postRequest('/seatMap/updateSeat', params)
}
export const addSeatInfo = (params) => {
    return postRequest('/seatMap/addSeat', params)
}
export const delSeatInfo = (params) => {
    return postRequest('/seatMap/delSeat', params)
}
export const updateSeatFloor = (params) => {
    return postRequest('/seatMap/updateFloor', params)
}