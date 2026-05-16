
import React, { useState } from 'react';

const RetailReturnView: React.FC = () => {
  const [ticketNo, setTicketNo] = useState('');
  const [showConfirm, setShowConfirm] = useState(false);

  const mockTicketData = {
    id: 'RET-88452140',
    date: '2024-03-22 14:20',
    items: [
      { name: 'iPhone 15', qty: 1, price: 5999 },
      { name: 'AirPods Pro', qty: 2, price: 1899 }
    ],
    total: 9797
  };

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">零售退货</h1>
          <p className="text-gray-500 text-sm">凭证核对、授权退款及库存返还。</p>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-6">
           {/* Search Box */}
           <div className="bg-white p-8 rounded-3xl shadow-sm border border-gray-100">
              <h3 className="font-bold text-gray-800 mb-6">查找零售单据</h3>
              <div className="flex gap-4">
                 <div className="flex-1 relative">
                    <input 
                      type="text" 
                      placeholder="扫描小票条码或输入流水号..." 
                      className="w-full pl-12 pr-4 py-4 bg-gray-50 border border-gray-200 rounded-2xl focus:ring-2 focus:ring-blue-500 outline-none"
                      value={ticketNo}
                      onChange={(e) => setTicketNo(e.target.value)}
                    />
                    <i className="fa-solid fa-barcode absolute left-4 top-1/2 -translate-y-1/2 text-gray-400 text-xl"></i>
                 </div>
                 <button className="px-8 py-4 bg-blue-600 text-white font-black rounded-2xl shadow-lg shadow-blue-500/20 active:scale-95 transition-all">检索单据</button>
              </div>
              <div className="mt-4 flex gap-3">
                 <button className="text-xs text-blue-600 font-bold hover:underline"><i className="fa-solid fa-shield-halved mr-1"></i> 无票授权退货</button>
                 <button className="text-xs text-gray-400 font-bold hover:underline">退货说明规范</button>
              </div>
           </div>

           {/* Receipt Content */}
           {ticketNo && (
              <div className="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden animate-in slide-in-from-top-4 duration-300">
                 <div className="p-6 bg-gray-50/50 border-b border-gray-100 flex justify-between items-center">
                    <span className="text-xs font-bold text-gray-400 uppercase">单据内容明细</span>
                    <span className="text-xs text-gray-500">流水号: {mockTicketData.id}</span>
                 </div>
                 <div className="p-6 overflow-x-auto">
                    <table className="w-full text-left text-sm">
                       <thead>
                          <tr className="text-gray-400 font-bold border-b">
                             <th className="pb-4 w-10"><input type="checkbox" className="rounded" /></th>
                             <th className="pb-4">商品名称</th>
                             <th className="pb-4 text-center">可退数量</th>
                             <th className="pb-4 text-center">退货数量</th>
                             <th className="pb-4 text-right">退还金额</th>
                          </tr>
                       </thead>
                       <tbody className="divide-y divide-gray-50">
                          {mockTicketData.items.map((item, idx) => (
                             <tr key={idx} className="group">
                                <td className="py-4"><input type="checkbox" className="rounded" /></td>
                                <td className="py-4 font-bold text-gray-700">{item.name}</td>
                                <td className="py-4 text-center text-gray-400">{item.qty}</td>
                                <td className="py-4 text-center">
                                   <input type="number" defaultValue={0} max={item.qty} className="w-16 bg-gray-50 border border-gray-200 rounded px-2 py-1 text-center font-bold" />
                                </td>
                                <td className="py-4 text-right font-black text-red-600">¥ {(item.price).toLocaleString()}</td>
                             </tr>
                          ))}
                       </tbody>
                    </table>
                 </div>
              </div>
           )}
        </div>

        <div className="space-y-6">
           <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100">
              <h3 className="font-bold text-gray-800 mb-6">退货处理中心</h3>
              <div className="space-y-4">
                 <div>
                    <label className="block text-xs font-bold text-gray-400 mb-2 uppercase">退款方式</label>
                    <select className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl text-sm font-bold">
                       <option>原路退回 (微信)</option>
                       <option>现金退款</option>
                       <option>退回至会员余额</option>
                    </select>
                 </div>
                 <div>
                    <label className="block text-xs font-bold text-gray-400 mb-2 uppercase">退货原因</label>
                    <textarea placeholder="例如: 包装破损、买错了..." className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-blue-500 outline-none h-24 resize-none"></textarea>
                 </div>
                 <div className="pt-4 border-t border-dashed border-gray-200">
                    <div className="flex justify-between items-center mb-4">
                       <span className="text-sm font-bold text-gray-500">退款总额:</span>
                       <span className="text-2xl font-black text-red-600">¥ 0.00</span>
                    </div>
                    <button 
                      disabled={!ticketNo}
                      onClick={() => setShowConfirm(true)}
                      className="w-full py-4 bg-red-600 text-white font-black rounded-2xl shadow-xl shadow-red-500/20 active:scale-95 transition-all disabled:opacity-50"
                    >
                       提交退货处理
                    </button>
                 </div>
              </div>
           </div>

           <div className="bg-gradient-to-br from-gray-800 to-gray-900 p-6 rounded-3xl text-white shadow-xl">
              <div className="flex items-center gap-3 mb-4">
                 <div className="w-10 h-10 bg-white/10 rounded-xl flex items-center justify-center">
                    <i className="fa-solid fa-circle-exclamation text-xl text-yellow-400"></i>
                 </div>
                 <h4 className="font-bold">退货注意事项</h4>
              </div>
              <ul className="text-xs text-gray-400 space-y-2 list-disc pl-4 leading-relaxed">
                 <li>凭票退货限交易发生后 7 日内。</li>
                 <li>单笔退款超过 ¥1000 需主管指纹授权。</li>
                 <li>赠品需一并退回，否则扣除等额金额。</li>
                 <li>退货入库将自动同步更新总仓库存。</li>
              </ul>
           </div>
        </div>
      </div>

      {/* Auth Modal Mockup */}
      {showConfirm && (
        <div className="fixed inset-0 z-[100] flex items-center justify-center p-4">
           <div className="absolute inset-0 bg-black/60 backdrop-blur-sm" onClick={() => setShowConfirm(false)}></div>
           <div className="bg-white rounded-3xl shadow-2xl w-full max-w-sm p-8 text-center relative animate-in zoom-in-95">
              <div className="w-20 h-20 bg-yellow-100 text-yellow-600 rounded-full flex items-center justify-center mx-auto mb-6 text-3xl">
                 <i className="fa-solid fa-fingerprint"></i>
              </div>
              <h3 className="text-xl font-black text-gray-800 mb-2">主管授权验证</h3>
              <p className="text-sm text-gray-500 mb-8">检测到大额退款申请，请录入主管授权码或由主管刷卡确认。</p>
              <input type="password" placeholder="输入授权码..." className="w-full p-4 bg-gray-50 border border-gray-200 rounded-2xl text-center mb-4 tracking-[1em] focus:ring-2 focus:ring-blue-500 outline-none" />
              <div className="flex gap-3 mt-4">
                 <button onClick={() => setShowConfirm(false)} className="flex-1 py-3 bg-gray-100 text-gray-600 font-bold rounded-xl text-sm">取消</button>
                 <button onClick={() => { setShowConfirm(false); setTicketNo(''); }} className="flex-1 py-3 bg-blue-600 text-white font-bold rounded-xl text-sm shadow-lg shadow-blue-500/20">确认授权</button>
              </div>
           </div>
        </div>
      )}
    </div>
  );
};

export default RetailReturnView;
