
import React from 'react';

const PurchaseReturnView: React.FC = () => {
  const returns = [
    { id: 'TH2024032205', receiptNo: 'RK20240322001', supplier: '华为终端有限公司', goods: 'iPhone 15 Pro', qty: 2, reason: '屏幕瑕疵', status: '待审核', date: '2024-03-22' },
    { id: 'TH2024031810', receiptNo: 'RK20240321055', supplier: '联想北京销售部', goods: 'ThinkPad X1', qty: 1, reason: '规格发错', status: '已完成', date: '2024-03-18' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">采购退货</h1>
          <p className="text-gray-500 text-sm">关联入库单办理退货出库，并自动对冲应付账款。</p>
        </div>
        <button className="bg-red-600 hover:bg-red-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
          <i className="fa-solid fa-arrow-rotate-left mr-2"></i> 新增退货单
        </button>
      </div>

      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">退货单号</th>
                <th className="px-6 py-4">源入库单</th>
                <th className="px-6 py-4">供应商/商品</th>
                <th className="px-6 py-4 text-center">退货数量</th>
                <th className="px-6 py-4">退货原因</th>
                <th className="px-6 py-4">日期</th>
                <th className="px-6 py-4">状态</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {returns.map(item => (
                <tr key={item.id} className="hover:bg-red-50/20 transition-colors">
                  <td className="px-6 py-4 font-mono font-bold text-red-600">{item.id}</td>
                  <td className="px-6 py-4 font-mono text-blue-600 text-xs">{item.receiptNo}</td>
                  <td className="px-6 py-4">
                    <div className="font-bold text-gray-800">{item.supplier}</div>
                    <div className="text-[10px] text-gray-400">{item.goods}</div>
                  </td>
                  <td className="px-6 py-4 text-center font-bold text-red-600">-{item.qty}</td>
                  <td className="px-6 py-4 text-gray-500 italic">"{item.reason}"</td>
                  <td className="px-6 py-4 text-gray-500">{item.date}</td>
                  <td className="px-6 py-4">
                    <span className={`px-2 py-1 rounded-full text-[10px] font-bold uppercase ${
                      item.status === '已完成' ? 'bg-green-100 text-green-700' : 'bg-yellow-100 text-yellow-700'
                    }`}>
                      {item.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-red-600 hover:underline font-bold text-xs uppercase">详情</button>
                    {item.status === '待审核' && <button className="ml-3 text-green-600 hover:underline font-bold text-xs uppercase">审核确认</button>}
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

export default PurchaseReturnView;
