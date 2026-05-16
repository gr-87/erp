
import React, { useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { SIDEBAR_MENU } from '../constants';
import { MenuItem } from '../types';

interface SidebarProps {
  isOpen: boolean;
  setOpen: (open: boolean) => void;
}

const Sidebar: React.FC<SidebarProps> = ({ isOpen, setOpen }) => {
  const location = useLocation();
  const [expandedItems, setExpandedItems] = useState<number[]>([]);

  const toggleExpand = (id: number) => {
    setExpandedItems(prev => 
      prev.includes(id) ? prev.filter(i => i !== id) : [...prev, id]
    );
  };

  const NavItem: React.FC<{ item: MenuItem; depth?: number }> = ({ item, depth = 0 }) => {
    const hasChildren = item.children && item.children.length > 0;
    const isExpanded = expandedItems.includes(item.id);
    const isActive = location.pathname === item.path || (hasChildren && item.children?.some(child => child.path === location.pathname));

    return (
      <div className="w-full">
        {hasChildren ? (
          <div>
            <button
              onClick={() => toggleExpand(item.id)}
              className={`w-full flex items-center justify-between px-4 py-3 text-sm transition-colors duration-200 ${
                isActive ? 'text-blue-600 bg-blue-50 font-medium' : 'text-gray-600 hover:bg-gray-100'
              }`}
            >
              <div className="flex items-center">
                <i className={`fa-solid ${item.icon} w-5 mr-3 text-lg`}></i>
                {isOpen && <span>{item.name}</span>}
              </div>
              {isOpen && (
                <i className={`fa-solid fa-chevron-right transition-transform duration-200 text-xs ${isExpanded ? 'rotate-90' : ''}`}></i>
              )}
            </button>
            {isExpanded && isOpen && (
              <div className="bg-gray-50 border-l-4 border-blue-500 ml-4">
                {item.children?.map(child => (
                  <Link
                    key={child.id}
                    to={child.path}
                    className={`block px-8 py-2 text-xs transition-colors duration-200 ${
                      location.pathname === child.path ? 'text-blue-600 font-bold bg-blue-100' : 'text-gray-500 hover:text-blue-500'
                    }`}
                  >
                    <i className={`fa-solid ${child.icon} mr-2`}></i>
                    {child.name}
                  </Link>
                ))}
              </div>
            )}
          </div>
        ) : (
          <Link
            to={item.path}
            className={`flex items-center px-4 py-3 text-sm transition-colors duration-200 ${
              location.pathname === item.path ? 'text-blue-600 bg-blue-50 border-r-4 border-blue-600 font-medium' : 'text-gray-600 hover:bg-gray-100'
            }`}
          >
            <i className={`fa-solid ${item.icon} w-5 mr-3 text-lg`}></i>
            {isOpen && <span>{item.name}</span>}
          </Link>
        )}
      </div>
    );
  };

  return (
    <aside 
      className={`bg-white shadow-xl transition-all duration-300 ease-in-out border-r border-gray-200 flex flex-col overflow-hidden ${
        isOpen ? 'w-64' : 'w-20'
      }`}
    >
      <div className="h-16 flex items-center justify-center border-b border-gray-100 shrink-0">
        <div className="flex items-center space-x-2 px-4">
          <div className="w-10 h-10 bg-blue-600 rounded-lg flex items-center justify-center">
            <i className="fa-solid fa-rocket text-white text-xl"></i>
          </div>
          {isOpen && <span className="text-xl font-bold bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-transparent">智能 ERP</span>}
        </div>
      </div>
      
      <nav className="flex-1 overflow-y-auto py-4 scrollbar-hide">
        {SIDEBAR_MENU.map(item => (
          <NavItem key={item.id} item={item} />
        ))}
      </nav>

      <div className="p-4 border-t border-gray-100 bg-gray-50">
        <button 
          onClick={() => setOpen(!isOpen)}
          className="w-full flex items-center justify-center p-2 rounded-lg hover:bg-white hover:shadow-sm text-gray-500"
        >
          <i className={`fa-solid ${isOpen ? 'fa-angles-left' : 'fa-angles-right'}`}></i>
        </button>
      </div>
    </aside>
  );
};

export default Sidebar;
