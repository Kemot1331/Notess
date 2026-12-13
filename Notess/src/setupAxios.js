import axios from "axios";

axios.interceptors.request.use((config) => {
    const token = localStorage.getItem("token");
    if(token != null){
        config.headers.Authorization = "Bearer " + token;
    }
    return config;
});

axios.interceptors.response.use(
    (response) => {
        return response;
    },
    (error) => {
        const status = error.response?.status;
        const url = error.config?.url;
        const isAuthRequest = url?.includes("/api/auth/");

        if((status === 401 || status === 403) && !isAuthRequest){
            localStorage.removeItem("token");
            localStorage.removeItem("username");
            window.location.reload();
        }
        return Promise.reject(error);
    }
);