import React, { useState } from 'react';
import { Button, Form, Input, Modal } from 'antd';
import AccService from '../../services/AccService';


const DoiMatKhauModai = ({ show, close }) => {
  const [form] = Form.useForm(); 
  const [loading, setLoading] = useState(false);
  const accService = new AccService();
  const userName = localStorage.getItem("username");

  
  const handleSubmit = async () => {
    try {
      const values = await form.validateFields(); 
      setLoading(true);
      const acc = { sdt: userName, matKhau: values.matKhau, matKhauMoi: values.matKhauMoi };
      const res = await accService.changePass(acc);

      console.log(res);
      
      if(res.status === 200){
        alert("Đổi mật khẩu thành công");
        form.resetFields();
        close();
      } 
    } catch (error) {
      alert("Lỗi khi đổi mật khẩu");
    }
     setLoading(false);
  };

  return (
    <Modal
      title="Đổi mật khẩu"
      open={show}
      onOk={handleSubmit} 
      confirmLoading={loading} 
      onCancel={close}
      okText="Xác nhận"
      cancelText="Hủy"
    >
      <Form form={form} layout="vertical">
        <Form.Item
          name="matKhau"
          label="Mật khẩu cũ"
          rules={[{ required: true, message: "Vui lòng nhập mật khẩu cũ" }]}
        >
          <Input.Password placeholder="Nhập mật khẩu cũ" />
        </Form.Item>
        <Form.Item
          name="matKhauMoi"
          label="Mật khẩu mới"
          rules={[{ required: true, message: "Vui lòng nhập mật khẩu mới" }]}
        >
          <Input.Password placeholder="Nhập mật khẩu mới" />
        </Form.Item>
        <Form.Item
          name="xacNhan"
          label="Xác nhận mật khẩu"
          dependencies={["matKhauMoi"]}
          rules={[
            { required: true, message: "Vui lòng xác nhận mật khẩu" },
            ({ getFieldValue }) => ({
              validator(_, value) {
                if (!value || getFieldValue("matKhauMoi") === value) {
                  return Promise.resolve();
                }
                return Promise.reject("Mật khẩu xác nhận không khớp");
              },
            }),
          ]}
        >
          <Input.Password placeholder="Nhập lại mật khẩu mới" />
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default DoiMatKhauModai;
