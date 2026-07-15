import { useEffect, useState } from "react";
import { Navigate } from "react-router-dom";

import { useDispatch, useSelector } from "react-redux";
import { setIsLogin } from "../../redux/slide/TaiKhoanSlice";
import AuthService from "../../services/AuthService";


// true = luôn check với BE (an toàn hơn, chậm hơn)
// false = chỉ check Redux store (nhanh hơn)
const STRICT_CHECK = true;

const PrivateRoute = ({ children }) => {
  const [isChecking, setIsChecking] = useState(true);
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const service = new AuthService();
  const dispatch = useDispatch();

  // lấy user từ redux
  const user = useSelector((state) => state.TaiKhoan.taiKhoan);

  useEffect(() => {
    if (STRICT_CHECK) {
      // strict: luôn gọi BE
      service
        .me()
        .then((res) => {
          setIsAuthenticated(true);
          dispatch(setIsLogin(res.data));
        })
        .catch(() => setIsAuthenticated(false))
        .finally(() => setIsChecking(false));
    } else {
      // fast: chỉ check redux
      setIsAuthenticated(!!user);
      setIsChecking(false);
    }
  }, [dispatch, user]);

  if (isChecking) return null; // hoặc loader spinner

  return isAuthenticated ? children : <Navigate to="/login" replace />;
};

export default PrivateRoute;
