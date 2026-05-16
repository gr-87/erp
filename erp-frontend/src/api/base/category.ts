import { get, post, put, del } from '@/utils/request'
import type { CategoryTreeVO, CategoryDTO } from '@/types/base'

/**
 * 获取分类树
 */
export function getCategoryTree() {
  return get<CategoryTreeVO[]>('/base/categories/tree')
}

/**
 * 获取分类列表(平铺)
 */
export function getCategoryList() {
  return get<any[]>('/base/categories')
}

/**
 * 新增分类
 */
export function addCategory(data: CategoryDTO) {
  return post('/base/categories', data)
}

/**
 * 修改分类
 */
export function updateCategory(id: number, data: CategoryDTO) {
  return put(`/base/categories/${id}`, data)
}

/**
 * 删除分类
 */
export function deleteCategory(id: number) {
  return del(`/base/categories/${id}`)
}
