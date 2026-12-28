import axios from "axios"
import store from "../store/store";
import { logout } from "../store/authSlice";

let accessToken = null;
let refreshPromise = null;//to prevent race condition

export const setAccessToken = (token) => { accessToken = token}

const api = axios.create({
    baseURL:import.meta.env.VITE_API_URL,
    withCredentials:true,
});

export function refreshSession(){
    refreshPromise ??= api
    .post("/auth/refresh")
    .then(({data}) => {
      setAccessToken(data.accessToken);
      return data.user;
    }) 
    .finally(()=>refreshPromise = null)
    return refreshPromise;
}

api.interceptors.request.use((config) =>{
  if(accessToken && !config.url.startsWith("/auth/")){
    config.headers.Authorization= `Bearer ${accessToken}`;
  }
  return config;
});

//handle 401s
api.interceptors.response.use(
  //	Successful HTTP response, return it
  (response) => response,
  // Failed HTTP response,let max 1 retry
  async(error) =>{
    const original = error.config;
    if (!original) throw error;
    const canRetry = 
          error.response?.status === 401 &&
          !original._retried &&
          !original.url.startsWith("/auth/");//wrong credentials,register case cant fixed by refreshSession

          if(!canRetry) throw error;
          original._retried = true;

          try {
            await refreshSession();
          } catch (refreshError) {
            setAccessToken(null);
            store.dispatch(logout());
            throw refreshError;
          }
          //refresh success
      return api(original);
  }

)
export default api;
