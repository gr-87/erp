
import React, { useState } from 'react';

const GoodsManagementView: React.FC = () => {
  const [showModal, setShowModal] = useState(false);
  const [activeTab, setActiveTab] = useState('basic');

  const goods = [
    { id: 1, code: 'IPH15P', name: 'iPhone 15 Pro', category: '手机', spec: '256G 蓝色', unit: '台', salePrice: 7999, costPrice: 6500, status: '上架', stock: 15 },
    { id: 2, code: 'MACM3', name: 'MacBook M3', category: '电脑', spec: '16G+512G', unit: '台', salePrice: 12999, costPrice: 10500, status: '上架', stock: 50 },
    { id: 3, code: 'AIR3', name: 'AirPods 3', category: '耳机', spec: '标准版', unit: '个', salePrice: 1399, costPrice: 900, status: '上架', stock: 5 },
    { id: 4, code: 'IPADP', name: 'iPad Pro', category: '平板', spec: '11英寸 M2', unit: '台', salePrice: 6599, costPrice: 5200, status: '下架', stock: 0 },
  ];

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">商品管理</h1>
          <p className="text-gray-500 text-sm">定义商品档案、维护价格体系及库存安全阈值。</p>
        </div>
        <button 
          onClick={() => setShowModal(true)}
          className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95"
        >
          <i className="fa-solid fa-plus mr-2"></i> 新增商品
        </button>
      </div>

      <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
           <input type="text" placeholder="按编码或名称搜索..." className="px-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm" />
           <select className="px-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm">
              <option>全部分类</option>
              <option>手机</option>
              <option>电脑</option>
              <option>耳机</option>
           </select>
           <select className="px-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm">
              <option>全部状态</option>
              <option>上架</option>
              <option>下架</option>
              <option>停用</option>
           </select>
           <button className="bg-gray-100 hover:bg-gray-200 text-gray-600 font-bold py-2 rounded-lg text-sm transition-colors">重置条件</button>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">商品编码</th>
                <th className="px-6 py-4">商品信息</th>
                <th className="px-6 py-4">规格/单位</th>
                <th className="px-6 py-4 text-right">销售价</th>
                <th className="px-6 py-4 text-center">状态</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {goods.map(g => (
                <tr key={g.id} className="hover:bg-blue-50/20 transition-colors">
                  <td className="px-6 py-4 font-mono font-bold text-blue-600">{g.code}</td>
                  <td className="px-6 py-4">
                     <div className="font-bold text-gray-800">{g.name}</div>
                     <div className="text-[10px] text-gray-400 uppercase">{g.category}</div>
                  </td>
                  <td className="px-6 py-4">
                     <div className="text-gray-600">{g.spec}</div>
                     <div className="text-[10px] text-gray-400">单位: {g.unit}</div>
                  </td>
                  <td className="px-6 py-4 text-right font-black text-gray-800">¥ {g.salePrice.toLocaleString()}</td>
                  <td className="px-6 py-4 text-center">
                    <span className={`px-2 py-1 rounded-full text-[10px] font-bold uppercase ${
                      g.status === '上架' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                    }`}>
                      {g.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-blue-600 hover:underline font-bold text-xs">编辑</button>
                    <button className="ml-3 text-red-600 hover:underline font-bold text-xs uppercase">停用</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Add Goods Modal */}
      {showModal && (
        <div className="fixed inset-0 z-[100] flex items-center justify-center p-4">
           <div className="absolute inset-0 bg-black/60 backdrop-blur-sm" onClick={() => setShowModal(false)}></div>
           <div className="bg-white rounded-3xl shadow-2xl w-full max-w-2xl relative animate-in zoom-in-95 overflow-hidden">
              <div className="p-6 bg-blue-600 text-white flex justify-between items-center">
                 <h3 className="text-xl font-bold">新增商品档案</h3>
                 <button onClick={() => setShowModal(false)}><i className="fa-solid fa-xmark"></i></button>
              </div>
              <div className="flex border-b">
                 <button onClick={() => setActiveTab('basic')} className={`px-6 py-3 text-sm font-bold ${activeTab === 'basic' ? 'text-blue-600 border-b-2 border-blue-600' : 'text-gray-400'}`}>基本信息</button>
                 <button onClick={() => setActiveTab('price')} className={`px-6 py-3 text-sm font-bold ${activeTab === 'price' ? 'text-blue-600 border-b-2 border-blue-600' : 'text-gray-400'}`}>价格库存</button>
              </div>
              <div className="p-8 space-y-4">
                 {activeTab === 'basic' ? (
                   <>
                     <div className="grid grid-cols-2 gap-4">
                        <div>
                           <label className="block text-xs font-bold text-gray-400 mb-2 uppercase">商品名称</label>
                           <input type="text" className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl" placeholder="例如: iPhone 15 Pro" />
                        </div>
                        <div>
                           <label className="block text-xs font-bold text-gray-400 mb-2 uppercase">商品编码</label>
                           <input type="text" className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl" placeholder="IPH15P" />
                        </div>
                        <div>
                           <label className="block text-xs font-bold text-gray-400 mb-2 uppercase">所属分类</label>
                           <select className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl"><option>手机</option></select>
                        </div>
                        <div>
                           <label className="block text-xs font-bold text-gray-400 mb-2 uppercase">规格型号</label>
                           <input type="text" className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl" placeholder="256G 蓝色" />
                        </div>
                     </div>
                     <div className="border-2 border-dashed border-gray-100 rounded-2xl p-8 text-center text-gray-400 hover:border-blue-500 cursor-pointer">
                        <i className="fa-solid fa-image text-3xl mb-2"></i>
                        <p className="text-xs">点击上传商品主图 (支持拖拽)</p>
                     </div>
                   </>
                 ) : (
                   <div className="grid grid-cols-2 gap-4">
                      <div>
                         <label className="block text-xs font-bold text-gray-400 mb-2 uppercase">成本价</label>
                         <input type="number" className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl" placeholder="¥ 0.00" />
                      </div>
                      <div>
                         <label className="block text-xs font-bold text-gray-400 mb-2 uppercase">建议零售价</label>
                         <input type="number" className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl" placeholder="¥ 0.00" />
                      </div>
                      <div>
                         <label className="block text-xs font-bold text-gray-400 mb-2 uppercase">安全库存</label>
                         <input type="number" className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl" placeholder="10" />
                      </div>
                      <div>
                         <label className="block text-xs font-bold text-gray-400 mb-2 uppercase">默认仓库</label>
                         <select className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl"><option>一号中心仓</option></select>
                      </div>
                   </div>
                 )}
                 <div className="pt-6">
                    <button className="w-full py-4 bg-blue-600 text-white font-black rounded-2xl shadow-xl shadow-blue-500/20 active:scale-95 transition-all">确认保存</button>
                 </div>
              </div>
           </div>
        </div>
      )}
    </div>
  );
};

export default GoodsManagementView;
