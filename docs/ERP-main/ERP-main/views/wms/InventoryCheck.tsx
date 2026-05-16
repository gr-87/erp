
import React, { useState } from 'react';

const InventoryCheck: React.FC = () => {
  const [step, setStep] = useState<'list' | 'create' | 'entry'>('list');

  const inventoryPlans = [
    { id: 'PD2024030101', name: '2024第一季度手机全盘', warehouse: '一号中心仓', status: '进行中', creator: 'admin', date: '2024-03-01' },
    { id: 'PD2024021502', name: '临时抽盘-电脑类', warehouse: '二号极速仓', status: '已完成', creator: 'admin', date: '2024-02-15' },
  ];

  const mockDetails = [
    { id: 1, name: 'iPhone 15 Pro', systemStock: 15, actualStock: 15, diff: 0 },
    { id: 2, name: 'MacBook M3', systemStock: 50, actualStock: 48, diff: -2 },
    { id: 3, name: 'AirPods 3', systemStock: 5, actualStock: 7, diff: 2 },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">库存盘点管理</h1>
          <p className="text-gray-500 text-sm">定期校准实物库存，自动生成盈亏报告。</p>
        </div>
        {step === 'list' && (
          <button 
            onClick={() => setStep('create')}
            className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg shadow-blue-500/30 transition-all active:scale-95"
          >
            <i className="fa-solid fa-plus mr-2"></i> 新建盘点任务
          </button>
        )}
      </div>

      {step === 'list' && (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-500 font-bold uppercase">
              <tr>
                <th className="px-6 py-4">单据编号</th>
                <th className="px-6 py-4">盘点名称</th>
                <th className="px-6 py-4">盘点仓库</th>
                <th className="px-6 py-4">状态</th>
                <th className="px-6 py-4">创建人</th>
                <th className="px-6 py-4">创建时间</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {inventoryPlans.map(plan => (
                <tr key={plan.id} className="hover:bg-gray-50 transition-colors">
                  <td className="px-6 py-4 font-mono font-bold text-blue-600">{plan.id}</td>
                  <td className="px-6 py-4 font-medium text-gray-800">{plan.name}</td>
                  <td className="px-6 py-4 text-gray-600">{plan.warehouse}</td>
                  <td className="px-6 py-4">
                    <span className={`px-2 py-1 rounded-full text-[10px] font-bold uppercase ${
                      plan.status === '进行中' ? 'bg-yellow-100 text-yellow-700' : 'bg-green-100 text-green-700'
                    }`}>
                      {plan.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-gray-500">{plan.creator}</td>
                  <td className="px-6 py-4 text-gray-500">{plan.date}</td>
                  <td className="px-6 py-4 text-right">
                    <button 
                      onClick={() => setStep('entry')}
                      className="text-blue-600 hover:underline font-bold text-xs uppercase"
                    >
                      {plan.status === '进行中' ? '开始盘点' : '查看报告'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {step === 'create' && (
        <div className="bg-white p-8 rounded-3xl shadow-xl border border-gray-100 max-w-2xl mx-auto animate-in slide-in-from-bottom-4 duration-300">
          <div className="flex items-center justify-between mb-8">
             <h2 className="text-xl font-black text-gray-800">新建盘点计划</h2>
             <button onClick={() => setStep('list')} className="text-gray-400 hover:text-gray-600"><i className="fa-solid fa-xmark text-xl"></i></button>
          </div>
          <form className="space-y-6">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label className="block text-sm font-bold text-gray-700 mb-2">盘点名称</label>
                <input type="text" placeholder="例如: 手机区月度盘点" className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none" />
              </div>
              <div>
                <label className="block text-sm font-bold text-gray-700 mb-2">盘点仓库</label>
                <select className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none">
                  <option>一号中心仓</option>
                  <option>二号极速仓</option>
                </select>
              </div>
            </div>
            <div>
              <label className="block text-sm font-bold text-gray-700 mb-2">盘点范围</label>
              <div className="grid grid-cols-3 gap-3">
                 <button type="button" className="py-3 border-2 border-blue-600 bg-blue-50 text-blue-700 font-bold rounded-xl text-sm">全盘</button>
                 <button type="button" className="py-3 border-2 border-gray-100 bg-gray-50 text-gray-500 font-bold rounded-xl text-sm">按分类抽盘</button>
                 <button type="button" className="py-3 border-2 border-gray-100 bg-gray-50 text-gray-500 font-bold rounded-xl text-sm">按商品抽盘</button>
              </div>
            </div>
            <div className="pt-6 border-t border-gray-100 flex justify-end space-x-3">
               <button type="button" onClick={() => setStep('list')} className="px-6 py-3 bg-gray-100 text-gray-600 font-bold rounded-xl hover:bg-gray-200 transition-colors">取消</button>
               <button type="button" onClick={() => setStep('entry')} className="px-8 py-3 bg-blue-600 text-white font-bold rounded-xl shadow-lg shadow-blue-500/30 hover:bg-blue-700 transition-all">生成明细并开始</button>
            </div>
          </form>
        </div>
      )}

      {step === 'entry' && (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 flex flex-col min-h-[500px] animate-in fade-in duration-300">
           <div className="p-6 border-b border-gray-100 bg-gray-50 flex items-center justify-between">
              <div>
                 <h2 className="font-bold text-gray-800">正在录入盘点明细</h2>
                 <p className="text-xs text-gray-500">单号: PD2024030101 | 仓库: 一号中心仓</p>
              </div>
              <div className="flex space-x-2">
                 <button onClick={() => setStep('list')} className="px-4 py-2 bg-white border border-gray-200 rounded-lg text-sm font-bold">暂存</button>
                 <button className="px-4 py-2 bg-green-600 text-white rounded-lg text-sm font-bold shadow-md">提交审核</button>
              </div>
           </div>
           <div className="flex-1 overflow-x-auto">
              <table className="w-full text-left text-sm">
                 <thead className="bg-white text-gray-500 font-bold uppercase border-b">
                    <tr>
                       <th className="px-6 py-4">商品名称</th>
                       <th className="px-6 py-4 text-center">账面库存</th>
                       <th className="px-6 py-4 text-center">实盘录入</th>
                       <th className="px-6 py-4 text-center">差异</th>
                       <th className="px-6 py-4">差异状态</th>
                    </tr>
                 </thead>
                 <tbody className="divide-y divide-gray-100">
                    {mockDetails.map(item => (
                       <tr key={item.id} className="hover:bg-blue-50/20 transition-colors">
                          <td className="px-6 py-4 font-bold text-gray-700">{item.name}</td>
                          <td className="px-6 py-4 text-center font-mono">{item.systemStock}</td>
                          <td className="px-6 py-4 text-center">
                             <input type="number" defaultValue={item.actualStock} className="w-20 text-center py-1 border border-gray-200 rounded-md focus:ring-2 focus:ring-blue-500 outline-none" />
                          </td>
                          <td className={`px-6 py-4 text-center font-black ${item.diff === 0 ? 'text-gray-400' : item.diff > 0 ? 'text-green-600' : 'text-red-600'}`}>
                             {item.diff > 0 ? `+${item.diff}` : item.diff}
                          </td>
                          <td className="px-6 py-4 text-center">
                             {item.diff === 0 ? (
                               <span className="text-gray-400 text-[10px] font-bold uppercase">无差异</span>
                             ) : item.diff > 0 ? (
                               <span className="text-green-600 text-[10px] font-bold uppercase">盘盈</span>
                             ) : (
                               <span className="text-red-600 text-[10px] font-bold uppercase">盘亏</span>
                             )}
                          </td>
                       </tr>
                    ))}
                 </tbody>
              </table>
           </div>
        </div>
      )}
    </div>
  );
};

export default InventoryCheck;
