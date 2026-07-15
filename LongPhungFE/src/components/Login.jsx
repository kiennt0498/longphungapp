import React from "react";
import { Button, Form, Input } from "antd";
import { FaUserCircle } from "react-icons/fa";
import AuthService from "../services/AuthService";
import { setIsLogin } from "../redux/slide/TaiKhoanSlice";
import { useDispatch } from "react-redux";
import { useNavigate } from "react-router-dom";
import { toast } from "react-toastify";

const Login = () => {
  const dispatch = useDispatch();
  const service = new AuthService();
  const navigate = useNavigate();

  const onFinish = async (values) => {
    try {
      const acc = { username: values.sdt, password: values.matKhau };
      const res = await service.login(acc);
      console.log(res);
      localStorage.setItem("token", res.data.token);
      
      if (res.status === 200) {
        // gọi /me để lấy thông tin người dùng
        const me = await service.me();
        dispatch(setIsLogin(me.data));
        localStorage.setItem("maNV", me.data.maNV);
        localStorage.setItem("username", me.data.username);
        localStorage.setItem("chucVu", me.data.chucVu);
        localStorage.setItem("boPhan", me.data.boPhan);
        localStorage.setItem("khu", me.data.khu);
        localStorage.setItem("xuong",me.data.xuong );
        localStorage.setItem("name",me.data.name)
        

        toast.success("Đăng nhập thành công");
        navigate("/taikhoan/lich-su-lam-viec");
      } else {
        toast.error("Đăng nhập thất bại");
      }
    } catch (error) {
      console.error(error);
      toast.error("Đăng nhập thất bại");
    }
  };

  return (
    <div style={{ padding: 20 }}>
      <div className="iconlogin">
        <FaUserCircle />
      </div>
      <Form
        name="basic"
        className="formLogin"
        labelCol={{ span: 8 }}
        wrapperCol={{ span: 16 }}
        onFinish={onFinish}
        autoComplete="off"
      >
        <Form.Item
          label="Số điện thoại"
          name="sdt"
          rules={[{ required: true, message: "Vui lòng nhập số điện thoại" }]}
        >
          <Input />
        </Form.Item>

        <Form.Item
          label="Mật khẩu"
          name="matKhau"
          rules={[{ required: true, message: "Vui lòng nhập mật khẩu" }]}
        >
          <Input.Password />
        </Form.Item>

        <Form.Item label={null}>
          <Button type="primary" htmlType="submit">
            Đăng nhập
          </Button>
        </Form.Item>
      </Form>
    </div>
  );
};

export default Login;
