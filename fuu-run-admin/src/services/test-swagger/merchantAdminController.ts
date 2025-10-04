// @ts-ignore
/* eslint-disable */
import { request } from 'umi';

export type MerchantInfo = {
  id?: number;
  name?: string;
  logo?: string;
  addressDetail?: string;
  lon?: string;
  lat?: string;
  contactName?: string;
  contactPhone?: string;
  businessLicenseUrl?: string;
  foodLicenseUrl?: string;
  schoolId?: number;
  status?: number;
  statusDesc?: string;
  createTime?: string;
  updateTime?: string;
};

export type TableDataInfoMerchant = {
  code?: number;
  msg?: string;
  total?: number;
  rows?: MerchantInfo[];
};

export type MerchantListParams = {
  pageNum?: number;
  pageSize?: number;
  status?: number;
  schoolId?: number;
  keyword?: string;
};

/**
 * 商家分页查询
 * @param params 查询参数
 */
export async function listMerchants(params: MerchantListParams, options?: { [key: string]: any }) {
  return request<TableDataInfoMerchant>('/dev/merchant/admin/list', {
    method: 'GET',
    params,
    ...(options || {}),
  });
}

/**
 * 审核通过商家申请
 * @param merchantId 商家ID
 */
export async function approveMerchant(merchantId: number, options?: { [key: string]: any }) {
  return request<API.RVoid>(`/dev/merchant/admin/approve/${merchantId}`, {
    method: 'POST',
    ...(options || {}),
  });
}

/**
 * 审核拒绝商家申请
 * @param merchantId 商家ID
 */
export async function rejectMerchant(merchantId: number, options?: { [key: string]: any }) {
  return request<API.RVoid>(`/dev/merchant/admin/reject/${merchantId}`, {
    method: 'POST',
    ...(options || {}),
  });
}
