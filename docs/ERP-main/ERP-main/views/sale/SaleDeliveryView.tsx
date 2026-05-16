
import React from 'react';

const SaleDeliveryView: React.FC = () => {
  const deliveries = [
    { id: 'FH2024032201', orderNo: 'SO2024032015', customer: '北京字节跳动', warehouse: '一号中心仓', logistics: '顺丰速运', tracking: 'SF14256385421', status: '已发货', date: '2024-03-22' },
    { id: 'FH2024032105', orderNo: 'SO2024031804', customer: '京东零售事业部', warehouse: '二号极速仓', logistics: '中通快递', tracking: 'ZT9987452144', status: '待发货', date: '-' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">销售发货</h1>
          <p className="text-gray-500 text-sm">关联销售订单进行出库操作，实时跟踪物流信息。</p>
        </div>
        <button className="bg-orange-600 hover:bg-orange-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
          <i className="fa-solid fa-truck-ramp-box mr-2"></i> 快速发货
        </button>
      </div>

      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">发货单号</th>
                <th className="px-6 py-4">源订单号</th>
                <th className="px-6 py-4">客户/收货仓库</th>
                <th className="px-6 py-4">物流信息</th>
                <th className="px-6 py-4 text-center">状态</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {deliveries.map(item => (
                <tr key={item.id} className="hover:bg-orange-50/20 transition-colors">
                  <td className="px-6 py-4 font-mono font-bold text-gray-800">{item.id}</td>
                  <td className="px-6 py-4 font-mono text-xs text-blue-600 underline">{item.orderNo}</td>
                  <td className="px-6 py-4">
                    <div className="font-bold text-gray-800">{item.customer}</div>
                    <div className="text-xs text-gray-400">发货仓: {item.warehouse}</div>
                  </td>
                  <td className="px-6 py-4">
                    {item.tracking ? (
                      <div>
                        <div className="text-xs font-bold text-gray-700">{item.logistics}</div>
                        <div className="text-xs text-gray-400">{item.tracking}</div>
                      </div>
                    ) : (
                      <span className="text-gray-300 italic">暂无单号</span>
                    )}
                  </td>
                  <td className="px-6 py-4 text-center">
                    <span className={`px-2 py-1 rounded-full text-[10px] font-bold uppercase ${
                      item.status === '已发货' ? 'bg-green-100 text-green-700' : 'bg-orange-100 text-orange-700'
                    }`}>
                      {item.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-orange-600 hover:underline font-bold text-xs uppercase">
                      {item.status === '待发货' ? '确认发货' : '轨迹查询'}
                    </button>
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

export default SaleDeliveryView;
