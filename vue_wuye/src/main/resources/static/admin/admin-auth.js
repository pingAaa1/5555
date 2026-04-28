// Attach JWT token to all axios requests in admin panel
(function() {
    var token = sessionStorage.getItem('token');
    if (token) {
        axios.defaults.headers.common['Authorization'] = 'Bearer ' + token;
    }
    // If token expires, redirect to admin login
    axios.interceptors.response.use(function(resp) {
        return resp;
    }, function(error) {
        if (error.response && error.response.status === 401) {
            alert('登录已过期，请重新登录');
            window.location.href = 'index.html';
        }
        return Promise.reject(error);
    });
})();
