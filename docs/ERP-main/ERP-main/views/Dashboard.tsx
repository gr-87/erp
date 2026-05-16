
import React from 'react';
import { 
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer,
  LineChart, Line, AreaChart, Area, Cell, PieChart, Pie
} from 'recharts';
import { useNavigate } from 'react-router-dom';

const businessData = [
  { name: '周一', 销售收入: 4000, 采购支出: 2400 },
  { name: '周二', 销售收入: 3000, 采购支出: 1398 },
  { name: '周三', 销售收入: 2000, 采购支出: 9800 },
  { name: '周四', 销售收入: 2780, 采购支出: 3908 },
  { name: '周五', 销售收入: 1890, 采购支出: 4800 },
  { name: '周六', 销售收入: 2390, 采购支出: 3800 },
  { name: '周日', 销售收入: 3490, 采购支出: 4300 },
];

const categoryData = [
  { name: '智能手机', value: 45, color: '#3b82f6' },
  { name: '笔记本电脑', value: 25, color: '#6366f1' },
  { name: '数码配件', value: 20, color: '#8b5cf6' },
  { name: '办公设备', value: 10, color: '#f59e0b' },
];

const Dashboard: React.FC = () => {
  const navigate = useNavigate();

  const StatCard = ({ title, value, icon, trend, color, subValue }: any) => (
    <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100 flex flex-col justify-between hover:shadow-xl transition-all duration-300 group">
      <div className="flex items-start justify-between mb-4">
        <div className={`w-12 h-12 rounded-2xl ${color} flex items-center justify-center text-white text-xl shadow-lg`}>
          <i className={`fa-solid ${icon}`}></i>
        </div>
        <div className={`text-xs font-bold px-2 py-1 rounded-full ${trend.startsWith('+') ? 'bg-green-50 text-green-600' : 'bg-red-50 text-red-600'}`}>
          {trend}
        </div>
      </div>
      <div>
        <p className="text-gray-400 text-xs font-bold uppercase tracking-wider mb-1">{title}</p>
        <h3 className="text-2xl font-black text-gray-800">{value}</h3>
        {subValue && <p className="text-[10px] text-gray-400 mt-1">{subValue}</p>}
      </div>
    </div>
  );

  const Shortcut = ({ icon, label, path, color }: any) => (
    <button 
      onClick={() => navigate(path)}
      className="flex flex-col items-center justify-center p-4 bg-white rounded-2xl border border-gray-100 hover:border-blue-500 hover:shadow-md transition-all group active:scale-95"
    >
      <div className={`w-10 h-10 rounded-xl ${color} flex items-center justify-center text-white mb-2 group-hover:scale-110 transition-transform`}>
        <i className={`fa-solid ${icon}`}></i>
      </div>
      <span className="text-xs font-bold text-gray-600">{label}</span>
    </button>
  );

  return (
    <div className="space-y-8 pb-10 animate-in fade-in duration-700">
      {/* 顶部标题栏 - 已清理无逻辑控件 */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-black text-gray-800 tracking-tight">智能经营看板</h1>
          <p className="text-gray-500 text-sm mt-1 flex items-center">
            <span className="w-2 h-2 bg-green-500 rounded-full mr-2 animate-pulse"></span>
            系统正常运行中 · 业务数据已实时更新
          </p>
        </div>
        <div className="flex space-x-3">
          <button 
            onClick={() => navigate('/sale/order')}
            className="px-5 py-2.5 bg-blue-600 text-white rounded-xl text-sm font-black hover:bg-blue-700 shadow-lg shadow-blue-600/20 transition-all active:scale-95 flex items-center"
          >
            <i className="fa-solid fa-file-circle-plus mr-2"></i> 创建销售单
          </button>
        </div>
      </div>

      {/* 核心指标矩阵 */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard title="累计销售额" value="¥ 1,284,300" icon="fa-sack-dollar" trend="+12.5%" color="bg-blue-600" subValue="含零售与批发订单" />
        <StatCard title="采购支出" value="¥ 856,200" icon="fa-cart-flatbed" trend="+5.2%" color="bg-indigo-600" subValue="本月待支付 ¥42,000" />
        <StatCard title="库存总估值" value="¥ 4,520,000" icon="fa-warehouse" trend="-0.8%" color="bg-emerald-600" subValue="3个品类库存紧张" />
        <StatCard title="经营净利润" value="¥ 428,100" icon="fa-chart-pie" trend="+15.2%" color="bg-purple-600" subValue="净利率 28.4%" />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* 经营趋势分析 */}
        <div className="lg:col-span-2 bg-white p-8 rounded-[2rem] shadow-sm border border-gray-100">
          <div className="flex items-center justify-between mb-8">
             <div>
                <h3 className="text-lg font-black text-gray-800">收支动态平衡</h3>
                <p className="text-xs text-gray-400 uppercase font-bold tracking-widest mt-1">Cash Flow Analysis</p>
             </div>
             <div className="flex items-center gap-4 text-xs font-bold">
                <span className="flex items-center text-blue-600"><span className="w-3 h-1 bg-blue-600 mr-2 rounded-full"></span> 销售收入</span>
                <span className="flex items-center text-gray-400"><span className="w-3 h-1 bg-gray-400 mr-2 rounded-full"></span> 采购支出</span>
             </div>
          </div>
          <div className="h-[350px]">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={businessData}>
                <defs>
                  <linearGradient id="colorIncome" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#3b82f6" stopOpacity={0.15}/>
                    <stop offset="95%" stopColor="#3b82f6" stopOpacity={0}/>
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                <XAxis dataKey="name" axisLine={false} tickLine={false} tick={{fill: '#94a3b8', fontSize: 12}} dy={15} />
                <YAxis axisLine={false} tickLine={false} tick={{fill: '#94a3b8', fontSize: 12}} />
                <Tooltip 
                  contentStyle={{borderRadius: '20px', border: 'none', boxShadow: '0 25px 50px -12px rgba(0,0,0,0.25)'}}
                  cursor={{stroke: '#3b82f6', strokeWidth: 2}}
                />
                <Area type="monotone" dataKey="销售收入" stroke="#3b82f6" strokeWidth={4} fillOpacity={1} fill="url(#colorIncome)" />
                <Area type="monotone" dataKey="采购支出" stroke="#94a3b8" strokeWidth={2} fillOpacity={0} strokeDasharray="5 5" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* 快捷中心与待办 - 已映射真实路径 */}
        <div className="space-y-6">
          <div className="bg-white p-8 rounded-[2rem] shadow-sm border border-gray-100">
             <h3 className="text-lg font-black text-gray-800 mb-6 flex items-center">
                <i className="fa-solid fa-bolt-lightning text-yellow-500 mr-3"></i>
                智能快捷入口
             </h3>
             <div className="grid grid-cols-2 gap-4">
                <Shortcut icon="fa-cash-register" label="快速收银" path="/pos/cashier" color="bg-blue-500" />
                <Shortcut icon="fa-file-circle-plus" label="销售开单" path="/sale/order" color="bg-indigo-500" />
                <Shortcut icon="fa-truck-field" label="采购入库" path="/purchase/receipt" color="bg-emerald-500" />
                <Shortcut icon="fa-clipboard-check" label="库存盘点" path="/wms/inventory" color="bg-purple-500" />
             </div>
          </div>

          <div className="bg-gradient-to-br from-gray-800 to-gray-900 p-8 rounded-[2rem] text-white shadow-2xl relative overflow-hidden group">
             <div className="absolute top-0 right-0 p-8 opacity-10 group-hover:rotate-12 transition-transform">
                <i className="fa-solid fa-bell text-8xl"></i>
             </div>
             <h3 className="text-lg font-black mb-6 flex items-center relative z-10">
                <span className="w-2 h-2 bg-red-500 rounded-full mr-3"></span>
                高优先级待办
             </h3>
             <div className="space-y-4 relative z-10">
                <div 
                  onClick={() => navigate('/purchase/request')}
                  className="flex items-center justify-between p-3 bg-white/5 hover:bg-white/10 rounded-xl transition-colors cursor-pointer border border-white/5"
                >
                   <div className="flex items-center">
                      <i className="fa-solid fa-clock-rotate-left text-yellow-500 mr-3"></i>
                      <span className="text-xs font-bold text-gray-300">待审批采购申请</span>
                   </div>
                   <span className="text-xs font-black bg-red-500 px-2 py-0.5 rounded-full">5</span>
                </div>
                <div 
                   onClick={() => navigate('/wms/stock')}
                   className="flex items-center justify-between p-3 bg-white/5 hover:bg-white/10 rounded-xl transition-colors cursor-pointer border border-white/5"
                >
                   <div className="flex items-center">
                      <i className="fa-solid fa-triangle-exclamation text-orange-500 mr-3"></i>
                      <span className="text-xs font-bold text-gray-300">库存紧张预警</span>
                   </div>
                   <span className="text-xs font-black bg-orange-500 px-2 py-0.5 rounded-full">3</span>
                </div>
                <div 
                   onClick={() => navigate('/sale/delivery')}
                   className="flex items-center justify-between p-3 bg-white/5 hover:bg-white/10 rounded-xl transition-colors cursor-pointer border border-white/5"
                >
                   <div className="flex items-center">
                      <i className="fa-solid fa-truck-fast text-blue-500 mr-3"></i>
                      <span className="text-xs font-bold text-gray-300">今日待发货订单</span>
                   </div>
                   <span className="text-xs font-black bg-blue-500 px-2 py-0.5 rounded-full">12</span>
                </div>
             </div>
             <button 
                onClick={() => navigate('/purchase/request')}
                className="w-full mt-6 py-3 bg-white/10 hover:bg-white/20 rounded-xl text-xs font-bold transition-all border border-white/10 uppercase tracking-widest"
             >
                进入审批中心
             </button>
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
         {/* 库存结构 */}
         <div className="bg-white p-8 rounded-[2rem] shadow-sm border border-gray-100">
            <h3 className="text-lg font-black text-gray-800 mb-6">库存品类资产结构</h3>
            <div className="h-64 relative">
               <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                     <Pie
                        data={categoryData}
                        innerRadius={65}
                        outerRadius={85}
                        paddingAngle={8}
                        dataKey="value"
                     >
                        {categoryData.map((entry, index) => (
                           <Cell key={`cell-${index}`} fill={entry.color} cornerRadius={10} />
                        ))}
                     </Pie>
                     <Tooltip />
                  </PieChart>
               </ResponsiveContainer>
               <div className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none">
                  <span className="text-[10px] text-gray-400 font-bold uppercase">总库存资产</span>
                  <span className="text-xl font-black text-gray-800">¥ 452万</span>
               </div>
            </div>
            <div className="mt-6 grid grid-cols-2 gap-4">
               {categoryData.map(item => (
                  <div key={item.name} className="flex items-center p-2 rounded-xl bg-gray-50/50">
                     <span className="w-2 h-2 rounded-full mr-2" style={{backgroundColor: item.color}}></span>
                     <span className="text-[10px] font-bold text-gray-600 truncate">{item.name}</span>
                     <span className="ml-auto text-[10px] font-black text-gray-400">{item.value}%</span>
                  </div>
               ))}
            </div>
         </div>

         {/* 最近交易流水 - 映射至库存流水页面 */}
         <div className="lg:col-span-2 bg-white rounded-[2rem] shadow-sm border border-gray-100 overflow-hidden flex flex-col">
            <div className="p-8 border-b border-gray-100 flex items-center justify-between">
               <div>
                  <h3 className="text-lg font-black text-gray-800">业务全链路流水</h3>
                  <p className="text-xs text-gray-400 mt-1 uppercase font-bold tracking-tighter">Real-time Transaction Stream</p>
               </div>
               <button 
                  onClick={() => navigate('/wms/flow')}
                  className="text-blue-600 text-xs font-black uppercase tracking-widest hover:underline"
               >
                  查看库存记录流水
               </button>
            </div>
            <div className="overflow-x-auto flex-1">
               <table className="w-full text-left text-sm">
                  <thead className="bg-gray-50/50 text-gray-400 font-bold uppercase border-b border-gray-100">
                     <tr>
                        <th className="px-8 py-4">单据号</th>
                        <th className="px-8 py-4">业务类型</th>
                        <th className="px-8 py-4">往来对象</th>
                        <th className="px-8 py-4 text-right">金额</th>
                        <th className="px-8 py-4 text-center">状态</th>
                     </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-50">
                     {[
                        { id: 'XS20240322', type: '销售入账', partner: '腾讯科技有限公司', amount: '+ ¥ 58,000.00', status: '已完成', color: 'text-green-600', icon: 'fa-arrow-up' },
                        { id: 'CG20240315', type: '采购支出', partner: '苹果中国有限公司', amount: '- ¥ 399,950.00', status: '部分入库', color: 'text-indigo-600', icon: 'fa-box-open' },
                        { id: 'RET20240322', type: '零售收款', partner: '散客 (POS)', amount: '+ ¥ 5,999.00', status: '已完成', color: 'text-green-600', icon: 'fa-cash-register' },
                        { id: 'FY20240321', type: '费用报销', partner: '行政部 - 张三', amount: '- ¥ 120.00', status: '待审核', color: 'text-yellow-600', icon: 'fa-receipt' },
                        { id: 'DB20240320', type: '库存调拨', partner: '一号仓 -> 二号仓', amount: '---', status: '进行中', color: 'text-blue-600', icon: 'fa-right-left' },
                     ].map((row, i) => (
                        <tr key={i} className="hover:bg-blue-50/20 transition-all duration-300 group">
                           <td className="px-8 py-5 font-black text-gray-800 font-mono tracking-tighter">{row.id}</td>
                           <td className="px-8 py-5">
                              <div className="flex items-center">
                                 <i className={`fa-solid ${row.icon} mr-2 text-gray-400 group-hover:text-blue-500`}></i>
                                 <span className="font-bold text-gray-600">{row.type}</span>
                              </div>
                           </td>
                           <td className="px-8 py-5 text-gray-500 font-medium">{row.partner}</td>
                           <td className={`px-8 py-5 text-right font-black ${row.amount.startsWith('+') ? 'text-green-600' : 'text-red-500'}`}>{row.amount}</td>
                           <td className="px-8 py-5 text-center">
                              <span className={`px-3 py-1 rounded-full text-[10px] font-black uppercase ${
                                 row.status === '已完成' ? 'bg-green-100 text-green-700' :
                                 row.status === '待审核' || row.status === '进行中' ? 'bg-yellow-100 text-yellow-700' : 'bg-indigo-100 text-indigo-700'
                              }`}>
                                 {row.status}
                              </span>
                           </td>
                        </tr>
                     ))}
                  </tbody>
               </table>
            </div>
         </div>
      </div>
    </div>
  );
};

export default Dashboard;
