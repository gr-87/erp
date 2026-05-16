// 应付账款
export interface Payable {
  id: number
  payableNo: string
  supplierId: number
  supplierName: string
  billType: string
  billId: number
  billNo: string
  billDate: string
  payableAmount: number
  paidAmount: number
  unpaidAmount: number
  status: number
  dueDate: string
  remark: string
  createTime: string
}

// 应收账款
export interface Receivable {
  id: number
  receivableNo: string
  customerId: number
  customerName: string
  billType: string
  billId: number
  billNo: string
  billDate: string
  receivableAmount: number
  receivedAmount: number
  unreceiveAmount: number
  status: number
  dueDate: string
  remark: string
  createTime: string
}

// 付款单
export interface Payment {
  id: number
  paymentNo: string
  supplierId: number
  supplierName: string
  paymentDate: string
  totalAmount: number
  paymentMethod: number
  bankAccount: string
  voucherUrl: string
  status: number
  operatorId: number
  operatorName: string
  auditUserId: number
  auditUserName: string
  auditTime: string
  auditRemark: string
  remark: string
  createTime: string
}

// 付款明细
export interface PaymentItem {
  id: number
  paymentId: number
  payableId: number
  payableNo: string
  payableAmount: number
  unpaidAmount: number
  thisPayAmount: number
  remark: string
}

// 付款单详情
export interface PaymentDetail extends Payment {
  items: PaymentItem[]
}

// 收款单
export interface Receipt {
  id: number
  receiptNo: string
  customerId: number
  customerName: string
  receiptDate: string
  totalAmount: number
  receiptMethod: number
  bankAccount: string
  voucherUrl: string
  status: number
  operatorId: number
  operatorName: string
  auditUserId: number
  auditUserName: string
  auditTime: string
  auditRemark: string
  remark: string
  createTime: string
}

// 收款明细
export interface ReceiptItem {
  id: number
  receiptId: number
  receivableId: number
  receivableNo: string
  receivableAmount: number
  unreceivedAmount: number
  thisReceiptAmount: number
  remark: string
}

// 收款单详情
export interface ReceiptDetail extends Receipt {
  items: ReceiptItem[]
}

// 费用类型
export interface ExpenseType {
  id: number
  typeCode: string
  typeName: string
  parentId: number
  sort: number
  status: number
}

// 费用单
export interface Expense {
  id: number
  expenseNo: string
  expenseTypeId: number
  expenseTypeName: string
  deptId: number
  deptName: string
  expenseDate: string
  amount: number
  paymentMethod: number
  applicantId: number
  applicantName: string
  description: string
  voucherUrl: string
  status: number
  auditUserId: number
  auditUserName: string
  auditTime: string
  auditRemark: string
  payTime: string
  remark: string
  createTime: string
}

// 账龄分析
export interface AgingAnalysis {
  notDue: number
  days1To30: number
  days31To60: number
  days61To90: number
  daysOver90: number
  total: number
}

// 查询参数
export interface PayableQuery {
  pageNum: number
  pageSize: number
  supplierId?: number
  status?: number
  startDate?: string
  endDate?: string
  overdue?: boolean
}

export interface ReceivableQuery {
  pageNum: number
  pageSize: number
  customerId?: number
  status?: number
  startDate?: string
  endDate?: string
  overdue?: boolean
}

export interface PaymentQuery {
  pageNum: number
  pageSize: number
  paymentNo?: string
  supplierId?: number
  status?: number
  startDate?: string
  endDate?: string
}

export interface ReceiptQuery {
  pageNum: number
  pageSize: number
  receiptNo?: string
  customerId?: number
  status?: number
  startDate?: string
  endDate?: string
}

export interface ExpenseQuery {
  pageNum: number
  pageSize: number
  expenseNo?: string
  expenseTypeId?: number
  deptId?: number
  status?: number
  startDate?: string
  endDate?: string
}

// 付款DTO
export interface PaymentDTO {
  supplierId: number
  paymentDate: string
  totalAmount: number
  paymentMethod?: number
  bankAccount?: string
  voucherUrl?: string
  remark?: string
  items: {
    payableId: number
    thisPayAmount: number
    remark?: string
  }[]
}

// 收款DTO
export interface ReceiptDTO {
  customerId: number
  receiptDate: string
  totalAmount: number
  receiptMethod?: number
  bankAccount?: string
  voucherUrl?: string
  remark?: string
  items: {
    receivableId: number
    thisReceiptAmount: number
    remark?: string
  }[]
}

// 费用DTO
export interface ExpenseDTO {
  expenseTypeId: number
  deptId?: number
  expenseDate: string
  amount: number
  paymentMethod?: number
  description?: string
  voucherUrl?: string
  remark?: string
}
