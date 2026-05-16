
import React from 'react';

const StockFlow: React.FC = () => {
  const flows = [
    { id: 1, time: '2024-03-20 14:20', type: '采购入库', goods: 'iPhone 15 Pro', warehouse: '一号中心仓', change: '+20', balance: '15', docNo: 'CG2024032001', color: 'text-green-600' },
    { id: 2, time: '2024-03-20 12:45', type: '销售出库', goods: 'MacBook M3', warehouse: '二号极速仓', change: '-2', balance: '48', docNo: 'XS2024032005', color: 'text-red-600' },
    { id: 3, time: '2024-03-19 18:30', type: '零售POS出库', goods: 'AirPods 3', warehouse: '一号中心仓', change: '-1', balance: '5', docNo: 'POS2024031912', color: 'text-red-600' },
    { id: 4, time: '2024-03-19 15:10', type: '盘点调整(盘盈)', goods: 'AirPods 3', warehouse: '一号中心仓', change: '+2', balance: '6', docNo: 'PD2024031901', color: 'text-green-600' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">库存流水</h1>
          <p className="text-gray-500 text-sm">全链条库存变动记录，每一步皆可追溯。</p>
        </div>
      </div>

      <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
          <input type="text" placeholder="单据号/商品名" className="px-4 py-2 border border-gray-200 rounded-xl text-sm" />
          <select className="px-4 py-2 border border-gray-200 rounded-xl text-sm">
             <option>全部类型</option>
             <option>采购入库</option>
             <option>销售出库</option>
             <option>零售出库</option>
             <option>调拨出库</option>
          </select>
          <input type="date" className="px-4 py-2 border border-gray-200 rounded-xl text-sm" />
          <button className="bg-blue-600 text-white font-bold py-2 rounded-xl text-sm shadow-md">开始筛选</button>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">变动时间</th>
                <th className="px-6 py-4">业务类型</th>
                <th className="px-6 py-4">商品名称</th>
                <th className="px-6 py-4">所在仓库</th>
                <th className="px-6 py-4 text-center">变动量</th>
                <th className="px-6 py-4 text-center">结存</th>
                <th className="px-6 py-4">关联单据</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {flows.map(f => (
                <tr key={f.id} className="hover:bg-gray-50 transition-colors group">
                  <td className="px-6 py-4 text-gray-500 font-mono text-xs">{f.time}</td>
                  <td className="px-6 py-4">
                     <span className="font-bold text-gray-700">{f.type}</span>
                  </td>
                  <td className="px-6 py-4 font-medium text-gray-800">{f.goods}</td>
                  <td className="px-6 py-4 text-gray-500">{f.warehouse}</td>
                  <td className={`px-6 py-4 text-center font-black ${f.color}`}>{f.change}</td>
                  <td className="px-6 py-4 text-center font-bold text-gray-800">{f.balance}</td>
                  <td className="px-6 py-4">
                    <button className="px-3 py-1 bg-gray-100 text-blue-600 text-[10px] font-bold rounded-lg hover:bg-blue-600 hover:text-white transition-all">
                       {f.docNo}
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

export default StockFlow;
