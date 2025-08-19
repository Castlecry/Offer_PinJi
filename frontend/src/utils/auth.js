
export const getToken = () => {
  return localStorage.getItem('userToken') || '';
};

/**
 * 保存token到localStorage（登录时调用）
 * @param {string} token - 登录成功后返回的token
 */
export const setToken = (token) => {
  localStorage.setItem('userToken', token);
};

/**
 * 清除token（退出登录时调用）
 */
export const removeToken = () => {
  localStorage.removeItem('userToken');
};

/**
 * 获取角色信息
 * @returns {string} 角色标识（如：'admin', 'user', 'guest'）
 */
export const getRole = () => {
  return localStorage.getItem('userRole') || '';
};

/**
 * 保存角色信息到localStorage（登录/权限变更时调用）
 * @param {string} role - 角色标识
 */
export const setRole = (role) => {
  localStorage.setItem('userRole', role);
};

/**
 * 清除角色信息（退出登录时调用）
 */
export const removeRole = () => {
  localStorage.removeItem('userRole');
};
export const setUsername = (name) => {
  localStorage.setItem('userName', name);
};

export const getusrname = () => {
  return localStorage.getItem('userName') || '';
};
export const removeUsername= () => {
  localStorage.removeItem('userName');
};