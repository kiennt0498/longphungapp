import { Divider, Form, Input, Modal } from "antd";
import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { toast } from "react-toastify";
import QuyTrinhService from "../../services/QuyTrinhService";
import { QuyTrinhEditor } from "./quyTrinhSX/QuyTrinhEditor";
import { updateQT } from "../../redux/slide/QuyTrinhSlice";

export default function QTChiTiet({ data, onClose, visible }) {
  const [form] = Form.useForm();
  const congDoansRedux = useSelector((state) => state.CongDoan.congDoans);
  const dispatch = useDispatch();
  const quyTrinhService = new QuyTrinhService();


  const [qtCache, setQtCache] = useState({});
  const [originalCongDoans, setOriginalCongDoans] = useState([]);

  console.log(data);
  

  useEffect(() => {
  if (!data || !visible) return;

  const mapped = mapCongDoanByQt(data);

  setOriginalCongDoans(mapped);

  form.setFieldsValue({
    tenQuyTrinh: data.tenQuyTrinh,
    congDoan: mapped,
  });
}, [data, visible]);

  const mapCongDoanByQt = (qt) => {
    return (
      qt?.quyTrinhCongDoans
        ?.map((item) => ({
          congDoanId: item.congDoan.id,
          tenCongDoan: item.congDoan.tenCongDoan,
          thuTu: item.thuTu,
        }))
        .sort((a, b) => a.thuTu - b.thuTu) || []
    );
  };

  const buildKey = (list) =>
    list.map((i, idx) => `${i.congDoanId}-${idx + 1}`).join("|");

  const isSameQuyTrinh = (a = [], b = []) => {
    if (a.length !== b.length) return false;
    return a.every((item, index) => {
      return item.congDoanId === b[index]?.congDoanId;
    });
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      const currentList = values.congDoan || [];

      if (isSameQuyTrinh(currentList, originalCongDoans)) {
        toast.info("Không có thay đổi");
        return;
      }

      await handleUpdateQT(values, currentList);

    } catch (err) {
      console.log(err);
    }
  };

  const handleUpdateQT = async (values, currentList) => {
    if (!values.tenQuyTrinh?.trim()) {
      toast.error("Vui lòng nhập tên quy trình");
      return;
    }

    try {
      const key = buildKey(currentList);

      let quyTrinhId;

      if (qtCache[key]) {
        quyTrinhId = qtCache[key];
      } else {
        const payloadQT = {
          tenQuyTrinh: values.tenQuyTrinh,
          congDoans: currentList.map((item, index) => ({
            congDoan: { id: item.congDoanId },
            thuTu: index + 1,
          })),
        };

        const finalData = data.id ? { id: data.id, ...payloadQT } : payloadQT;

        const res = await quyTrinhService.updateQT(finalData);
        console.log(res);
        
        quyTrinhId = res.data.id;

        dispatch(updateQT(res.data));
        
        setQtCache((prev) => ({
          ...prev,
          [key]: quyTrinhId,
        }));
      }

      

      toast.success("Cập nhật thành công");
      onClose();
      setOriginalCongDoans(currentList);

    } catch (err) {
      console.log(err);
    }
  };

  const handleClose = () => {
    form.resetFields();
    onClose();
  }

  return (
    <Modal
      title="Chi tiết quy trình"
      open={visible}
      onCancel={handleClose}
      onOk={handleSubmit}
      width={"50%"}
    >
      <Form form={form} layout="vertical">
      <Form.Item label="Tên quy trình" name="tenQuyTrinh">
        <Input />
      </Form.Item>

      <Divider />

      <Form.Item
        name="congDoan"
        label="Công đoạn"
        rules={[{ required: true }]}
      >
        <QuyTrinhEditor options={congDoansRedux} />
      </Form.Item>
    </Form>
    </Modal>
  );
}