import api,{setAccessToken} from "./client";
const authService = {
    createAccount : async function ({name,email,password}) {
                        await api.post("/auth/register", { name, email, password })
                        return this.login({email,password})
                    },
    login         :   async function ({email,password}) {
                        const {data} = await api.post("/auth/login", { email, password });
                        setAccessToken(data.accessToken);
                        return data.user;
                    },
    getCurrentUser :  async function () {
                        const {data} =await api.get("/users/me");
                        return data;
                    },
    logout         :  async function () {
                         await api.post("/auth/logout");
                         setAccessToken(null);
                    }          
};
export default authService;
