
import React from 'react';
import { 
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  LineChart, Line, AreaChart, Area, Cell, PieChart, Pie
} from 'recharts';

const hourlyData = [
  { time: '08:00', sales: 120 }, { time: '10:00', sales: 450 }, { time: '12:00', sales: 880 },
  { time: '14:00', sales: 520 }, { time: '16:00', sales: 690 }, { time: '18:00', sales: 1100 },
  { time: '20:00', sales: 1450 }, { time: '22:00', sales: 320 }
];

const cashierPerformance = [
  { name: '王晓梅', amount: 45800, count: 124, avg: 369 },
  { name: '李强', amount: 38200, count: 98, avg: 389 },
  { name: '张悦', amount: 31500, count: 115, avg: 273 },
  { name: 'admin', amount: 15400, count: 42, avg: 366 }
];

const paymentRatio = [
  { name: '微信支付', value: 45, color: '#10b981' },
  { name: '支付宝', value: 35, color: '#3b82f6' },
  { name: '现金/其他', value: 20, color: '#f59e0b' }
];

const RetailReportView: React.FC = () => {
  return (
    <div className="space-y-6 animate-in fade-in duration-500 pb-10">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">零售业务看板</h1>
          <p className="text-gray-500 text-sm">洞察门店流量高峰，评估收银效率与支付偏好。</p>
        </div>
        <div className="flex gap-2">
           <button className="px-4 py-2 bg-white border border-gray-200 rounded-xl text-sm font-bold text-gray-600">
             <i className="fa-solid fa-calendar mr-2"></i> 今日 (2024-03-22)
           </button>
           <button className="px-4 py-2 bg-blue-600 text-white rounded-xl text-sm font-bold shadow-lg">
             <i className="fa-solid fa-file-export mr-2"></i> 导出经营周报
           </button>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100 border-t-4 border-t-blue-600">
            <p className="text-gray-400 text-xs font-bold uppercase mb-1">今日总零售额</p>
            <h3 className="text-2xl font-black text-gray-800">¥ 132,450.00</h3>
            <div className="mt-4 flex items-center text-[10px] font-bold text-green-500">
               <i className="fa-solid fa-arrow-up mr-1"></i> +8.4% 较昨日同期
            </div>
         </div>
         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100 border-t-4 border-t-indigo-600">
            <p className="text-gray-400 text-xs font-bold uppercase mb-1">总成单笔数</p>
            <h3 className="text-2xl font-black text-gray-800">386 <span className="text-sm font-normal text-gray-400">单</span></h3>
            <div className="mt-4 flex items-center text-[10px] font-bold text-green-500">
               <i className="fa-solid fa-arrow-up mr-1"></i> +12.0%
            </div>
         </div>
         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100 border-t-4 border-t-emerald-600">
            <p className="text-gray-400 text-xs font-bold uppercase mb-1">零售客单价</p>
            <h3 className="text-2xl font-black text-gray-800">¥ 343.13</h3>
            <div className="mt-4 flex items-center text-[10px] font-bold text-red-500">
               <i className="fa-solid fa-arrow-down mr-1"></i> -3.5%
            </div>
         </div>
         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100 border-t-4 border-t-amber-600">
            <p className="text-gray-400 text-xs font-bold uppercase mb-1">退货率</p>
            <h3 className="text-2xl font-black text-gray-800">1.2%</h3>
            <div className="mt-4 flex items-center text-[10px] font-bold text-green-500">
               <i className="fa-solid fa-check-circle mr-1"></i> 优于行业水平
            </div>
         </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
         {/* Hourly Analysis */}
         <div className="lg:col-span-2 bg-white p-8 rounded-3xl shadow-sm border border-gray-100">
            <div className="flex items-center justify-between mb-8">
               <h3 className="font-black text-gray-800">零售时段峰值分析 (Hourly Sales)</h3>
               <span className="text-xs bg-blue-50 text-blue-600 px-3 py-1 rounded-full font-bold">午后/傍晚为高峰</span>
            </div>
            <div className="h-80">
               <ResponsiveContainer width="100%" height="100%">
                  <AreaChart data={hourlyData}>
                     <defs>
                        <linearGradient id="colorRetail" x1="0" y1="0" x2="0" y2="1">
                           <stop offset="5%" stopColor="#3b82f6" stopOpacity={0.1}/>
                           <stop offset="95%" stopColor="#3b82f6" stopOpacity={0}/>
                        </linearGradient>
                     </defs>
                     <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                     <XAxis dataKey="time" axisLine={false} tickLine={false} tick={{fill: '#94a3b8', fontSize: 12}} dy={10} />
                     <YAxis axisLine={false} tickLine={false} tick={{fill: '#94a3b8', fontSize: 12}} />
                     <Tooltip 
                        contentStyle={{borderRadius: '16px', border: 'none', boxShadow: '0 20px 25px -5px rgba(0,0,0,0.1)'}}
                     />
                     <Area type="monotone" dataKey="sales" stroke="#3b82f6" strokeWidth={4} fillOpacity={1} fill="url(#colorRetail)" />
                  </AreaChart>
               </ResponsiveContainer>
            </div>
         </div>

         {/* Payment Methods */}
         <div className="bg-white p-8 rounded-3xl shadow-sm border border-gray-100">
            <h3 className="font-black text-gray-800 mb-8 text-center">支付偏好分布</h3>
            <div className="h-64">
               <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                     <Pie
                        data={paymentRatio}
                        innerRadius={60}
                        outerRadius={80}
                        paddingAngle={5}
                        dataKey="value"
                     >
                        {paymentRatio.map((entry, index) => (
                           <Cell key={`cell-${index}`} fill={entry.color} />
                        ))}
                     </Pie>
                     <Tooltip />
                  </PieChart>
               </ResponsiveContainer>
            </div>
            <div className="mt-8 space-y-3">
               {paymentRatio.map(item => (
                  <div key={item.name} className="flex items-center justify-between">
                     <div className="flex items-center">
                        <span className="w-2 h-2 rounded-full mr-3" style={{backgroundColor: item.color}}></span>
                        <span className="text-sm text-gray-600">{item.name}</span>
                     </div>
                     <span className="text-sm font-black text-gray-800">{item.value}%</span>
                  </div>
               ))}
            </div>
         </div>
      </div>

      {/* Cashier Performance */}
      <div className="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden">
         <div className="p-6 border-b border-gray-100 flex items-center justify-between">
            <h3 className="font-black text-gray-800">收银员业绩琅琊榜 (Staff Ranking)</h3>
            <button className="text-blue-600 text-sm font-bold">详细考核月报 <i className="fa-solid fa-chevron-right ml-1"></i></button>
         </div>
         <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
               <thead className="bg-gray-50 text-gray-400 font-bold uppercase">
                  <tr>
                     <th className="px-6 py-4">排名</th>
                     <th className="px-6 py-4">收银员</th>
                     <th className="px-6 py-4">销售金额</th>
                     <th className="px-6 py-4">成单数</th>
                     <th className="px-6 py-4">平均客单价</th>
                     <th className="px-6 py-4">效率评分</th>
                  </tr>
               </thead>
               <tbody className="divide-y divide-gray-100">
                  {cashierPerformance.map((staff, idx) => (
                    <tr key={idx} className="hover:bg-gray-50 transition-colors">
                       <td className="px-6 py-4">
                          <span className={`w-6 h-6 rounded-full flex items-center justify-center text-[10px] font-black ${
                            idx === 0 ? 'bg-amber-100 text-amber-700' : 
                            idx === 1 ? 'bg-slate-100 text-slate-700' : 'bg-orange-50 text-orange-700'
                          }`}>
                             {idx + 1}
                          </span>
                       </td>
                       <td className="px-6 py-4 font-bold text-gray-800">{staff.name}</td>
                       <td className="px-6 py-4 font-black">¥ {staff.amount.toLocaleString()}</td>
                       <td className="px-6 py-4 text-gray-500">{staff.count} 笔</td>
                       <td className="px-6 py-4 text-gray-500 font-mono">¥ {staff.avg}</td>
                       <td className="px-6 py-4">
                          <div className="flex gap-1 text-[10px] text-amber-400">
                             <i className="fa-solid fa-star"></i>
                             <i className="fa-solid fa-star"></i>
                             <i className="fa-solid fa-star"></i>
                             <i className="fa-solid fa-star"></i>
                             <i className={`fa-solid fa-star ${idx > 1 ? 'opacity-20' : ''}`}></i>
                          </div>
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

export default RetailReportView;
