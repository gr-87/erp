
import React from 'react';
import { 
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  AreaChart, Area, Cell, PieChart, Pie
} from 'recharts';

const rankingData = [
  { name: 'iPhone 15 Pro', sales: 450, amount: 4500000 },
  { name: 'MacBook M3', sales: 320, amount: 4160000 },
  { name: 'AirPods 3', sales: 880, amount: 1230000 },
  { name: 'iPad Pro', sales: 210, amount: 1380000 },
  { name: 'Watch Series 9', sales: 150, amount: 470000 },
];

const marginData = [
  { month: '1月', 销售额: 120, 毛利: 45, 毛利率: 37.5 },
  { month: '2月', 销售额: 150, 毛利: 62, 毛利率: 41.3 },
  { month: '3月', 销售额: 180, 毛利: 85, 毛利率: 47.2 },
  { month: '4月', 销售额: 140, 毛利: 58, 毛利率: 41.4 },
  { month: '5月', 销售额: 210, 毛利: 95, 毛利率: 45.2 },
  { month: '6月', 销售额: 250, 毛利: 110, 毛利率: 44.0 },
];

const SalesReport: React.FC = () => {
  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">销售分析报表</h1>
          <p className="text-gray-500 text-sm">全方位洞察销售业绩、商品表现及毛利构成。</p>
        </div>
        <div className="flex gap-2">
           <button className="px-4 py-2 bg-white border border-gray-200 rounded-xl text-sm font-bold text-gray-600 hover:bg-gray-50 transition-all">
             <i className="fa-solid fa-calendar mr-2"></i> 本季度
           </button>
           <button className="px-4 py-2 bg-indigo-600 text-white rounded-xl text-sm font-bold shadow-lg shadow-indigo-500/20 hover:bg-indigo-700 transition-all">
             <i className="fa-solid fa-download mr-2"></i> 导出报表
           </button>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100 relative overflow-hidden group">
            <div className="absolute -right-4 -top-4 w-24 h-24 bg-indigo-50 rounded-full group-hover:scale-110 transition-transform duration-500"></div>
            <p className="text-gray-400 text-xs font-bold uppercase mb-2 relative z-10">总销售额 (本月)</p>
            <h3 className="text-3xl font-black text-gray-800 relative z-10">¥ 1.54M</h3>
            <div className="mt-4 text-[10px] font-bold text-green-500 flex items-center relative z-10">
               <i className="fa-solid fa-arrow-trend-up mr-1"></i> +12.5% 较上月
            </div>
         </div>
         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100 relative overflow-hidden group">
            <div className="absolute -right-4 -top-4 w-24 h-24 bg-emerald-50 rounded-full group-hover:scale-110 transition-transform duration-500"></div>
            <p className="text-gray-400 text-xs font-bold uppercase mb-2 relative z-10">平均客单价</p>
            <h3 className="text-3xl font-black text-gray-800 relative z-10">¥ 12,450</h3>
            <div className="mt-4 text-[10px] font-bold text-green-500 flex items-center relative z-10">
               <i className="fa-solid fa-arrow-trend-up mr-1"></i> +4.2%
            </div>
         </div>
         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100 relative overflow-hidden group">
            <div className="absolute -right-4 -top-4 w-24 h-24 bg-amber-50 rounded-full group-hover:scale-110 transition-transform duration-500"></div>
            <p className="text-gray-400 text-xs font-bold uppercase mb-2 relative z-10">成交订单数</p>
            <h3 className="text-3xl font-black text-gray-800 relative z-10">1,248 <span className="text-sm font-normal text-gray-400">单</span></h3>
            <div className="mt-4 text-[10px] font-bold text-red-500 flex items-center relative z-10">
               <i className="fa-solid fa-arrow-trend-down mr-1"></i> -1.2%
            </div>
         </div>
         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100 relative overflow-hidden group">
            <div className="absolute -right-4 -top-4 w-24 h-24 bg-purple-50 rounded-full group-hover:scale-110 transition-transform duration-500"></div>
            <p className="text-gray-400 text-xs font-bold uppercase mb-2 relative z-10">整体毛利率</p>
            <h3 className="text-3xl font-black text-gray-800 relative z-10">42.8%</h3>
            <div className="mt-4 text-[10px] font-bold text-indigo-500 flex items-center relative z-10">
               <i className="fa-solid fa-circle-info mr-1"></i> 处于健康区间
            </div>
         </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
         {/* 商品销量榜 */}
         <div className="bg-white p-8 rounded-3xl shadow-sm border border-gray-100">
            <div className="flex items-center justify-between mb-8">
               <h3 className="font-black text-gray-800">热门商品销量排行 (TOP 5)</h3>
               <select className="text-xs border-none bg-gray-50 rounded-lg focus:ring-0">
                  <option>按销量</option>
                  <option>按金额</option>
               </select>
            </div>
            <div className="h-80">
               <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={rankingData} layout="vertical">
                     <CartesianGrid strokeDasharray="3 3" horizontal={true} vertical={false} stroke="#f1f5f9" />
                     <XAxis type="number" hide />
                     <YAxis dataKey="name" type="category" axisLine={false} tickLine={false} width={100} tick={{fill: '#64748b', fontSize: 12}} />
                     <Tooltip 
                        contentStyle={{borderRadius: '16px', border: 'none', boxShadow: '0 20px 25px -5px rgba(0,0,0,0.1)'}}
                        cursor={{fill: '#f8fafc'}}
                     />
                     <Bar dataKey="sales" fill="#6366f1" radius={[0, 4, 4, 0]} barSize={20} />
                  </BarChart>
               </ResponsiveContainer>
            </div>
         </div>

         {/* 毛利分析 */}
         <div className="bg-white p-8 rounded-3xl shadow-sm border border-gray-100">
            <div className="flex items-center justify-between mb-8">
               <h3 className="font-black text-gray-800">毛利分析趋势 (Margin Analysis)</h3>
               <div className="flex items-center text-xs space-x-4">
                  <span className="flex items-center text-gray-500 font-bold"><span className="w-2 h-2 rounded-full bg-indigo-500 mr-2"></span> 销售额</span>
                  <span className="flex items-center text-gray-500 font-bold"><span className="w-2 h-2 rounded-full bg-emerald-500 mr-2"></span> 毛利润</span>
               </div>
            </div>
            <div className="h-80">
               <ResponsiveContainer width="100%" height="100%">
                  <AreaChart data={marginData}>
                     <defs>
                        <linearGradient id="colorSales" x1="0" y1="0" x2="0" y2="1">
                           <stop offset="5%" stopColor="#6366f1" stopOpacity={0.1}/>
                           <stop offset="95%" stopColor="#6366f1" stopOpacity={0}/>
                        </linearGradient>
                        <linearGradient id="colorMargin" x1="0" y1="0" x2="0" y2="1">
                           <stop offset="5%" stopColor="#10b981" stopOpacity={0.1}/>
                           <stop offset="95%" stopColor="#10b981" stopOpacity={0}/>
                        </linearGradient>
                     </defs>
                     <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                     <XAxis dataKey="month" axisLine={false} tickLine={false} tick={{fill: '#94a3b8', fontSize: 12}} dy={10} />
                     <YAxis axisLine={false} tickLine={false} tick={{fill: '#94a3b8', fontSize: 12}} />
                     <Tooltip 
                        contentStyle={{borderRadius: '16px', border: 'none', boxShadow: '0 20px 25px -5px rgba(0,0,0,0.1)'}}
                     />
                     <Area type="monotone" dataKey="销售额" stroke="#6366f1" strokeWidth={3} fillOpacity={1} fill="url(#colorSales)" />
                     <Area type="monotone" dataKey="毛利" stroke="#10b981" strokeWidth={3} fillOpacity={1} fill="url(#colorMargin)" />
                  </AreaChart>
               </ResponsiveContainer>
            </div>
         </div>
      </div>
    </div>
  );
};

export default SalesReport;
