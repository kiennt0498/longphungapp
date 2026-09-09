import React, { useEffect, useMemo, useState } from "react";
import {
  Form,
  Input,
  Button,
  Card,
  Select,
  Row,
  Col,
  InputNumber,
  Switch,
  Space,
  QRCode,
  Modal,
  Segmented,
  Checkbox,
} from "antd";
import { toast } from "react-toastify";
import { useDispatch, useSelector } from "react-redux";

import SanPhamService from "../../services/SanPhamService";
import PhieuInService from "../../services/PhieuInService";
import QuyTrinhService from "../../services/QuyTrinhService";
import CongDoanService from "../../services/CongDoanService";

import { setListSP } from "../../redux/slide/SanPhamSlice";
import { addQT, setList } from "../../redux/slide/QuyTrinhSlice";
import { setListCD } from "../../redux/slide/CongDoanSlice";

import { QuyTrinhEditor } from "../quyTrinh/quyTrinhSX/QuyTrinhEditor";
import { Grid } from "antd";
import { add } from "@dnd-kit/utilities";
import DonHangService from "../../services/DonHangService";
const { useBreakpoint } = Grid;

const ChotDonForm = ({ item }) => {
  const [form] = Form.useForm();

  const [listSPs, setListSPs] = useState([]);
  const [capToc, setCapToc] = useState(false);
  const [text, setText] = useState("");
  const [originalCongDoans, setOriginalCongDoans] = useState([]);
  const [openModalQT, setOpenModalQT] = useState(false);
  const [pendingCongDoans, setPendingCongDoans] = useState(null);
  const [qtName, setQtName] = useState("");
  const [skippedCongDoans, setSkippedCongDoans] = useState([]);
  const [openSkip, setOpenSkip] = useState(false);
  const [congDoanSelected, setCongDoanSelected] = useState([]);
  const [Idskips, setIdskips] = useState([]);
  const [onDefaule, setOnDefaule] = useState(false);

  // 🔥 cache quy trình clone
  const [qtCache, setQtCache] = useState({});

  const maNV = localStorage.getItem("maNV");

  const dispatch = useDispatch();

  const sanPhams = useSelector((state) => state.SanPham.sanPhams);
  const congDoansRedux = useSelector((state) => state.CongDoan.congDoans);
  const quyTrinhs = useSelector((state) => state.QuyTrinh.quyTrinhs);

  const quyTrinhOptions = useMemo(() => {
    return quyTrinhs.map((i) => ({
      value: i.id,
      label: i.tenQuyTrinh,
    }));
  }, [quyTrinhs]);

  const screens = useBreakpoint();
  const isMobile = !screens.md;

  // services (memo)
  const sanPhamService = useMemo(() => new SanPhamService(), []);
  const phieuInService = useMemo(() => new PhieuInService(), []);
  const quyTrinhService = useMemo(() => new QuyTrinhService(), []);
  const congDoanService = useMemo(() => new CongDoanService(), []);
  const donHangService = useMemo(() => new DonHangService(), []);
  const [openQR, setOpenQR] = useState(false);

  // helper map
  const mapCongDoan = (sp) => {
    return (
      sp?.quyTrinh?.quyTrinhCongDoans
        ?.map((item) => ({
          congDoanId: item.congDoan.id,
          tenCongDoan: item.congDoan.tenCongDoan,
          thuTu: item.thuTu,
        }))
        .sort((a, b) => a.thuTu - b.thuTu) || []
    );
  };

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

  // tạo key cache
  const buildKey = (list) =>
    list.map((i, idx) => `${i.congDoanId}-${idx + 1}`).join("|");

  const isSameQuyTrinh = (a = [], b = []) => {
    if (a.length !== b.length) return false;
    return a.every((item, index) => {
      return item.congDoanId === b[index]?.congDoanId;
    });
  };

  const fetchData = async () => {
    try {
      const [spRes, qtRes, cdRes] = await Promise.all([
        sanPhamService.getList(),
        quyTrinhService.getListQT(),
        congDoanService.getListCD(),
      ]);

      dispatch(setListSP(spRes.data));
      dispatch(setList(qtRes.data));
      dispatch(setListCD(cdRes.data));

      setListSPs(
        spRes.data.map((i) => ({
          value: i.id,
          label: i.tenSP,
        })),
      );
    } catch (err) {
      console.log(err);
    }
  };

  // load data
  useEffect(() => {
    fetchData();
  }, []);

  const spMap = useMemo(() => {
    const map = {};
    sanPhams.forEach((i) => (map[i.id] = i));
    return map;
  }, [sanPhams]);

  // chọn sản phẩm
  const onChangeSP = (value) => {
    const sp = spMap[value];

    if (!sp) return;

    const congDoanList = mapCongDoan(sp);

    setOriginalCongDoans(congDoanList);

    form.setFieldsValue({
      sanPham: value,
      quyTrinh: sp?.quyTrinh?.id,
      congDoan: congDoanList,
    });
  };

  const onChangeQT = (value) => {
    const qt = quyTrinhs.find((i) => i.id === value);
    if (!qt) return;

    const congDoanList = mapCongDoanByQt(qt);

    const listSelectCD = congDoanList.map((cd) => ({
      value: cd.congDoanId,
      label: cd.tenCongDoan,
    }));

    setCongDoanSelected(listSelectCD);

    setOriginalCongDoans(congDoanList);

    form.setFieldsValue({
      quyTrinh: qt.id,
      congDoan: congDoanList,
    });
  };

const submitPhieu = async (values, quyTrinhId) => {
  const payload = {
    dhctID: item?.id ?? null,
    maSanXuat: values.maSanXuat,
    nguoiGui: { id: maNV },
    quyTrinh: quyTrinhId,
    capToc,
    sanPham: { id: values.sanPham },
    chieuDai: values.chieuDai,
    chieuRong: values.chieuRong,
    soLuong: values.soLuong,
    onDefaule,
    congDoanSkip: Idskips,
  };

  console.log("payload:", payload);

  try {
    const isCreate = payload.dhctID === null || item?.phuongThuc === "createJob";

    const res = isCreate
      ? await phieuInService.createPhieuIn(payload)
      : await donHangService.updateDHCT(payload);

    if (![200, 201].includes(res?.status)) {
      toast.error("Lưu đơn thất bại!");
      return;
    }

    toast.success("Lưu đơn thành công!");

    if (res.status === 200) {
      setOpenQR(true);
      setText(values.maSanXuat);
    }

    form.resetFields();
    setOriginalCongDoans([]);
    setCapToc(false);
    fetchData();

  } catch (err) {
    console.error(err);
    toast.error("Lưu đơn thất bại!");
  }
};

  useEffect(() => {
    if (!item) return;

    form.setFieldsValue({
      maSanXuat: item.maSanXuat,
      chieuDai: item.chieuDai,
      chieuRong: item.chieuRong,
      soLuong: item.soLuong,
      sanPham: item.sanPham,
    });

    if (item.sanPham) {
      onChangeSP(item.sanPham);
    }
  }, [item]);

  console.log("item: ", item);

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      const currentList = values.congDoan || [];

      // nếu KHÔNG thay đổi → submit luôn
      if (isSameQuyTrinh(currentList, originalCongDoans)) {
        return submitPhieu(values, values.quyTrinh);
      }

      // nếu có thay đổi → mở modal
      setPendingCongDoans({ values, currentList });
      setOpenModalQT(true);
    } catch (err) {
      console.log(err);
    }
  };

  const handleCreateQT = async () => {
    if (!qtName.trim()) {
      toast.error("Vui lòng nhập tên quy trình");
      return;
    }

    try {
      const { values, currentList } = pendingCongDoans;

      const key = buildKey(currentList);

      let quyTrinhId;

      // check cache
      if (qtCache[key]) {
        quyTrinhId = qtCache[key];
      } else {
        const payloadQT = {
          tenQuyTrinh: qtName,
          congDoans: currentList.map((item, index) => ({
            congDoan: { id: item.congDoanId },
            thuTu: index + 1,
          })),
        };

        const res = await quyTrinhService.insterQT(payloadQT);
        quyTrinhId = res.data.id;

        setQtCache((prev) => ({
          ...prev,
          [key]: quyTrinhId,
        }));
      }

      dispatch(addQT({ id: quyTrinhId, tenQuyTrinh: qtName }));

      // submit phiếu
      await submitPhieu(values, quyTrinhId);

      // reset modal
      setOpenModalQT(false);
      setQtName("");
      setPendingCongDoans(null);
    } catch (err) {
      console.log(err);
    }
  };

  const handleChangeCDSkip = (selectedIds) => {
    setIdskips(selectedIds);
  };

  // submit
  // const handleSubmit = async () => {
  //   try {
  //     const values = await form.validateFields();
  //     const currentList = values.congDoan || [];

  //     let quyTrinhId = values.quyTrinh;

  //     // 🔥 detect thay đổi
  //     if (!isSameQuyTrinh(currentList, originalCongDoans)) {
  //       const key = buildKey(currentList);

  //       // 🔥 check cache
  //       if (qtCache[key]) {
  //         quyTrinhId = qtCache[key];
  //       } else {
  //         const payloadQT = {
  //           tenQuyTrinh: "QT custom " + Date.now(),
  //           congDoans: currentList.map((item, index) => ({
  //             congDoan: { id: item.congDoanId },
  //             thuTu: index + 1,
  //           })),
  //         };

  //         console.log(payloadQT);

  //         const res = await quyTrinhService.insterQT(payloadQT);

  //         quyTrinhId = res.data.id;

  //         // save cache
  //         setQtCache((prev) => ({
  //           ...prev,
  //           [key]: quyTrinhId,
  //         }));
  //       }
  //     }

  //     const payload = {
  //       maSanXuat: values.maSanXuat,
  //       nguoiGui: { id: maNV },
  //       quyTrinh: quyTrinhId,
  //       capToc,
  //       sanPham: { id: values.sanPham },
  //       chieuDai: values.chieuDai,
  //       chieuRong: values.chieuRong,
  //       soLuong: values.soLuong,
  //     };

  //     const res = await phieuInService.createPhieuIn(payload);

  //     if (res.status === 200) {
  //       toast.success("Lưu đơn thành công!");
  //       setOpenQR(true);
  //       setText(values.maSanXuat);
  //       form.resetFields();
  //       setOriginalCongDoans([]);
  //       setCapToc(false);
  //     } else {
  //       toast.error("Lên lệnh sản xuất thất bại!");
  //     }
  //   } catch (err) {
  //     console.log(err);
  //   }
  // };

  const downloadCanvasQRCode = () => {
    requestAnimationFrame(() => {
      const container = document.getElementById("qr-canvas");
      const canvas = container?.querySelector("canvas");

      if (!canvas) return;

      const url = canvas.toDataURL("image/png");

      const a = document.createElement("a");
      a.href = url;
      a.download = `QR_${text}.png`;
      a.click();
    });
  };

  const onChangeSkip = (checked) => {
    if (originalCongDoans.length === 0) {
      toast.error(
        "Vui lòng chọn sản phẩm hoặc quy trình trước khi thêm công đoạn bỏ qua",
      );

      return;
    }
    setOpenSkip(checked);

    const listSelectCD = originalCongDoans.map((cd) => ({
      value: cd.congDoanId,
      label: cd.tenCongDoan,
    }));

    setCongDoanSelected(listSelectCD);
  };

  const hideFill = item ? item.phuongThuc === "editDon" : false;

  return (
    <>
      <Card
        title={
          <div style={{ textAlign: "center", width: "100%" }}>
            {hideFill ? "Sửa đơn hàng" : "Lên lệnh sản xuất"}
          </div>
        }
        style={{
          maxWidth: 900,
          width: "100%",
          margin: "20px auto",
          padding: "16px",
        }}
      >
        <Form form={form} layout="vertical">
          <Form.Item label="Chế độ">
            <Switch
              checkedChildren="Gấp"
              unCheckedChildren="Thường"
              onChange={(checked) => setCapToc(checked)}
              checked={capToc}
            />
          </Form.Item>
          <Form.Item
            name="maSanXuat"
            label="Mã sản xuất"
            rules={[{ required: true }]}
          >
            <Input />
          </Form.Item>

          <Form.Item
            name="sanPham"
            label="Sản phẩm"
            rules={[{ required: true }]}
          >
            <Select
              options={listSPs}
              onChange={onChangeSP}
              showSearch
              filterOption={(input, option) =>
                option?.label?.toLowerCase().includes(input.toLowerCase())
              }
            />
          </Form.Item>

          <Row gutter={[16, 16]}>
            <Col xs={24} sm={12} md={8}>
              <Form.Item
                name="chieuDai"
                label="Dài"
                rules={[{ required: true }]}
              >
                <InputNumber style={{ width: "100%" }} controls={false} />
              </Form.Item>
            </Col>

            <Col xs={24} sm={12} md={8}>
              <Form.Item
                name="chieuRong"
                label="Rộng"
                rules={[{ required: true }]}
              >
                <InputNumber style={{ width: "100%" }} controls={false} />
              </Form.Item>
            </Col>

            <Col xs={24} sm={12} md={8}>
              <Form.Item
                name="soLuong"
                label="SL"
                rules={[
                  { required: true, message: "Vui lòng nhập số lượng" },
                  {
                    type: "number",
                    min: 1,
                    message: "Số lượng phải lớn hơn hoặc bằng 1",
                  },
                ]}
              >
                <InputNumber
                  style={{ width: "100%" }}
                  controls={false}
                  min={1}
                />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item name="quyTrinh" label="Quy trình" hidden={hideFill}>
            <Select
              options={quyTrinhOptions}
              onChange={onChangeQT}
              showSearch
              filterOption={(input, option) =>
                option?.label?.toLowerCase().includes(input.toLowerCase())
              }
            />
          </Form.Item>

          <Form.Item label="Thêm công đoạn bỏ qua" hidden={hideFill}>
            <Switch onChange={onChangeSkip} value={openSkip} />
          </Form.Item>

          <Form.Item
            hidden={!openSkip}
            name="congDoanSkip"
            label="Thêm công đoạn bỏ qua"
          >
            <Select
              mode="multiple"
              allowClear
              style={{ width: "100%" }}
              placeholder="Vui lòng chọn công đoạn bỏ qua"
              onChange={handleChangeCDSkip}
              options={congDoanSelected}
            />
          </Form.Item>

          <Form.Item
            name="congDoan"
            label="Công đoạn"
            hidden={hideFill}
            rules={[
              {
                validator: (_, value) =>
                  value && value.length > 0
                    ? Promise.resolve()
                    : Promise.reject(new Error("Vui lòng chọn công đoạn")),
              },
            ]}
          >
            <QuyTrinhEditor options={congDoansRedux} />
          </Form.Item>

          <Button type="primary" block size="large" onClick={handleSubmit}>
            Lưu đơn hàng
          </Button>
        </Form>
      </Card>
      <Modal
        open={openQR}
        onCancel={() => setOpenQR(false)}
        footer={null}
        title="Mã QR đơn hàng"
        centered
      >
        <div
          style={{
            display: "flex",
            flexDirection: "column",
            alignItems: "center", // 👉 center ngang
            justifyContent: "center",
            textAlign: "center",
          }}
        >
          <QRCode id="qr-canvas" type="canvas" value={text} size={200} />
          <Button
            type="primary"
            onClick={downloadCanvasQRCode}
            style={{ marginTop: "3%" }}
          >
            Tải mã QR
          </Button>
        </div>
      </Modal>

      <Modal
        open={openModalQT}
        onCancel={() => setOpenModalQT(false)}
        onOk={handleCreateQT}
        title="Nhập tên quy trình mới"
        okText="Tạo và gửi"
      >
        <Input
          placeholder="Nhập tên quy trình..."
          value={qtName}
          onChange={(e) => setQtName(e.target.value)}
        />
        <Checkbox onChange={(e) => setOnDefaule(e.target.checked)}>
          Lưu quy trình thành quy trình mặc định
        </Checkbox>
      </Modal>
    </>
  );
};

export default ChotDonForm;
