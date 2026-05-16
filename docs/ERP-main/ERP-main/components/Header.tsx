
import React, { useState } from 'react';
import { UserInfo } from '../types';

interface HeaderProps {
  user: UserInfo | null;
  onLogout: () => void;
  toggleSidebar: () => void;
}

const Header: React.FC<HeaderProps> = ({ user, onLogout, toggleSidebar }) => {
  const [isUserMenuOpen, setIsUserMenuOpen] = useState(false);

  return (
    <header className="h-16 bg-white border-b border-gray-200 flex items-center justify-between px-6 sticky top-0 z-30 shadow-sm">
      <div className="flex items-center space-x-4">
        <button 
          onClick={toggleSidebar}
          className="p-2 rounded-md text-gray-400 hover:text-gray-600 hover:bg-gray-100 transition-colors"
        >
          <i className="fa-solid fa-bars-staggered text-xl"></i>
        </button>
        <div className="text-sm font-medium text-gray-500 hidden md:block">
          首页 / 当前页面
        </div>
      </div>

      <div className="flex items-center space-x-6">
        <div className="relative hidden md:block w-64">
          <span className="absolute inset-y-0 left-0 pl-3 flex items-center">
            <i className="fa-solid fa-magnifying-glass text-gray-400"></i>
          </span>
          <input 
            type="text" 
            placeholder="全系统搜索..." 
            className="block w-full pl-10 pr-3 py-2 border border-gray-200 rounded-full bg-gray-50 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 transition-all"
          />
        </div>

        <button className="text-gray-400 hover:text-blue-600 relative p-1">
          <i className="fa-solid fa-bell text-xl"></i>
          <span className="absolute top-0 right-0 h-4 w-4 bg-red-500 rounded-full text-[10px] text-white flex items-center justify-center border-2 border-white">
            3
          </span>
        </button>

        <div className="relative">
          <button 
            onClick={() => setIsUserMenuOpen(!isUserMenuOpen)}
            className="flex items-center space-x-3 group"
          >
            <div className="text-right hidden sm:block">
              <p className="text-sm font-semibold text-gray-700">{user?.nickname || 'Admin'}</p>
              <p className="text-xs text-gray-500">{user?.deptName || '总部'}</p>
            </div>
            <img 
              src={user?.avatar || 'https://picsum.photos/40'} 
              className="w-10 h-10 rounded-full border-2 border-white shadow-md group-hover:border-blue-400 transition-all" 
              alt="avatar" 
            />
          </button>

          {isUserMenuOpen && (
            <div className="absolute right-0 mt-3 w-48 bg-white rounded-xl shadow-2xl border border-gray-100 overflow-hidden animate-in fade-in slide-in-from-top-2 duration-200">
              <div className="p-4 bg-gray-50 border-b">
                <p className="text-sm font-bold text-gray-800">{user?.username}</p>
                <p className="text-xs text-gray-500 truncate">{user?.roles.join(', ')}</p>
              </div>
              <button className="w-full text-left px-4 py-3 text-sm text-gray-700 hover:bg-blue-50 flex items-center transition-colors">
                <i className="fa-solid fa-user-gear mr-3 text-blue-500"></i> 个人中心
              </button>
              <button className="w-full text-left px-4 py-3 text-sm text-gray-700 hover:bg-blue-50 flex items-center transition-colors">
                <i className="fa-solid fa-key mr-3 text-blue-500"></i> 修改密码
              </button>
              <div className="border-t border-gray-100"></div>
              <button 
                onClick={onLogout}
                className="w-full text-left px-4 py-3 text-sm text-red-600 hover:bg-red-50 flex items-center transition-colors font-medium"
              >
                <i className="fa-solid fa-right-from-bracket mr-3"></i> 退出登录
              </button>
            </div>
          )}
        </div>
      </div>
    </header>
  );
};

export default Header;
