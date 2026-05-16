
export enum UserStatus {
  DISABLED = 0,
  ENABLED = 1
}

export interface UserInfo {
  id: number;
  username: string;
  nickname: string;
  avatar: string;
  deptName: string;
  roles: string[];
  permissions: string[];
}

export interface MenuItem {
  id: number;
  name: string;
  path: string;
  icon: string;
  children?: MenuItem[];
}

export interface Goods {
  id: number;
  goodsCode: string;
  goodsName: string;
  categoryName: string;
  spec: string;
  unitName: string;
  salePrice: number;
  stock: number;
}

export interface Order {
  id: number;
  orderNo: string;
  customerName: string;
  orderDate: string;
  totalAmount: number;
  status: number; // 0:Draft, 1:Pending, 2:Audit, 3:Partial, 4:Finished
}
