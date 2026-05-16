
import React from 'react';

const SaleReturnView: React.FC = () => {
  const returns = [
    { id: 'TH2024032205', orderNo: 'SO2024032015', customer: '北京字节跳动', reason: '规格型号错误', quality: '合格(入正品仓)', status: '已完成', date: '2024-03-22' },
    { id: 'TH2024032110', orderNo: 'SO2024031804', customer: '京东零售事业部', reason: '外观划痕', quality: '不合格(入次品仓)', status: '待处理', date: '2024-03-21' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">销售退货</h1>
          <p className="text-gray-500 text-sm">管理客户退货申请及质检入库流程。</p>
        </div>
        <button className="bg-red-600 hover:bg-red-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
          <i className="fa-solid fa-arrow-rotate-left mr-2"></i> 新增退货申请
        </button>
      </div>

      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">退货单号</th>
                <th className="px-6 py-4">客户信息</th>
                <th className="px-6 py-4">退货原因</th>
                <th className="px-6 py-4">质检结果</th>
                <th className="px-6 py-4">状态</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {returns.map(item => (
                <tr key={item.id} className="hover:bg-red-50/20 transition-colors">
                  <td className="px-6 py-4 font-mono font-bold text-gray-800">{item.id}</td>
                  <td className="px-6 py-4">
                    <div className="font-bold text-gray-800">{item.customer}</div>
                    <div className="text-xs text-gray-400 font-mono">原单: {item.orderNo}</div>
                  </td>
                  <td className="px-6 py-4 text-gray-600 italic">"{item.reason}"</td>
                  <td className="px-6 py-4">
                    <span className={`px-2 py-1 rounded text-xs font-medium ${item.quality.includes('不合格') ? 'bg-red-50 text-red-600' : 'bg-green-50 text-green-600'}`}>
                       {item.quality}
                    </span>
                  </td>
                  <td className="px-6 py-4">
                    <span className={`px-2 py-1 rounded-full text-[10px] font-bold uppercase ${
                      item.status === '已完成' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                    }`}>
                      {item.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-red-600 hover:underline font-bold text-xs">查看详情</button>
                    {item.status === '待处理' && <button className="ml-3 text-blue-600 hover:underline font-bold text-xs">质检确认</button>}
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

export default SaleReturnView;
