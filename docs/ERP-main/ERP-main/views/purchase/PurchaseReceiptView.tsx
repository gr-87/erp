
import React from 'react';

const PurchaseReceiptView: React.FC = () => {
  const receipts = [
    { id: 'RK20240322001', orderNo: 'PO20240315012', supplier: '华为终端有限公司', warehouse: '一号中心仓', qty: 20, date: '2024-03-22', status: '已入库', operator: 'admin' },
    { id: 'RK20240321055', orderNo: 'PO20240310005', supplier: '联想北京销售部', warehouse: '二号极速仓', qty: 50, date: '2024-03-21', status: '已入库', operator: '李四' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">采购入库</h1>
          <p className="text-gray-500 text-sm">核对到货数量，办理入库手续并自动更新库存。</p>
        </div>
        <button className="bg-emerald-600 hover:bg-emerald-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
          <i className="fa-solid fa-truck-ramp-box mr-2"></i> 新增入库单
        </button>
      </div>

      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="p-6 bg-gray-50/50 border-b border-gray-100 flex gap-4">
           <input type="text" placeholder="入库单号/采购单号" className="px-4 py-2 border border-gray-200 rounded-lg text-sm bg-white flex-1 max-w-sm" />
           <select className="px-4 py-2 border border-gray-200 rounded-lg text-sm bg-white">
              <option>全部仓库</option>
              <option>一号中心仓</option>
              <option>二号极速仓</option>
           </select>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-white text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">入库单号</th>
                <th className="px-6 py-4">源订单号</th>
                <th className="px-6 py-4">供应商/仓库</th>
                <th className="px-6 py-4 text-center">入库数量</th>
                <th className="px-6 py-4">入库日期</th>
                <th className="px-6 py-4">经办人</th>
                <th className="px-6 py-4">状态</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {receipts.map(r => (
                <tr key={r.id} className="hover:bg-emerald-50/20 transition-colors">
                  <td className="px-6 py-4 font-mono font-bold text-emerald-700">{r.id}</td>
                  <td className="px-6 py-4 font-mono text-blue-600 underline text-xs cursor-pointer">{r.orderNo}</td>
                  <td className="px-6 py-4">
                    <div className="font-bold text-gray-800">{r.supplier}</div>
                    <div className="text-[10px] text-gray-400 uppercase">{r.warehouse}</div>
                  </td>
                  <td className="px-6 py-4 text-center font-bold">{r.qty}</td>
                  <td className="px-6 py-4 text-gray-500">{r.date}</td>
                  <td className="px-6 py-4 text-gray-500">{r.operator}</td>
                  <td className="px-6 py-4">
                    <span className="px-2 py-1 rounded-full text-[10px] bg-green-100 text-green-700 font-bold uppercase">
                      {r.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-right text-emerald-600 font-bold text-xs uppercase cursor-pointer hover:underline">
                    详情 / 打印
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default PurchaseReceiptView;
