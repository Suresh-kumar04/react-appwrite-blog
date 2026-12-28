import { useEffect, useState } from 'react'
import {Provider, useDispatch} from 'react-redux'
import { refreshSession } from "./api/client"; 
import { login,logout } from './store/authSlice';

import { Header } from './components';
import { Outlet } from 'react-router-dom';


function App() {
  const [loading, setLoading] = useState(true);
  const dispatch = useDispatch();

  useEffect(() => {
  refreshSession()
    .then((user) => dispatch(login(user)))
    .catch(() => dispatch(logout()))
    .finally(() => setLoading(false));
}, [dispatch]);


  return !loading ? (
    <div className='min-h-screen flex flex-wrap content-between bg-gray-400'>
      <div className='w-full block'>
        <Header />
        <main>
         <Outlet />
        </main>
       
      </div>
    </div>
  ) : null
}

export default App
