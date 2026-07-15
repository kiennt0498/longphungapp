import { Badge, Form, Tabs } from "antd";
import React, {
  useEffect,
  useRef,
  useState,
  useCallback,
  useMemo,
} from "react";
import DonHangTabsTK from "./DonHangTabsTK";
import DonHangTabsCD from "./DonHangTabsCD";
import DonHangtabsHT from "./DonHangtabsHT";
import DonHangTabsHuy from "./DonHangTabsHuy";
import DonHangTabsXN from "./DonHangTabsXN";
import SockJS from "sockjs-client";
import { API_SOCKET } from "../../services/constans";
import { Client } from "@stomp/stompjs";
import { toast } from "react-toastify";
import DonHangService from "../../services/DonHangService";
import ModalHuyDon from "./ModalHuyDon";
import ImageService from "../../services/ImageService";
import { Navigate, useNavigate } from "react-router-dom";
import DonGuiPhieu from "./DonGuiPhieu";
import PhieuInService from "../../services/PhieuInService";
import moment from "moment";
import withRouter from "../../helpers/withRouter";

const DonHangList = () => {
  const [listDon, setListDon] = useState([]);
  const [listPhieu, setListPhieu] = useState([]);
  const [listCD, setListCD] = useState([]);

  const [countDon, setCountDon] = useState(0);
  const [countPhieu, setCountPhieu] = useState(0);
  const [countCD, setCountCD] = useState(0);

  const [page, setPage] = useState(1);
  const [size, setSize] = useState(50);
  const pageRef = useRef(1);

  const [idHuy, setIdHuy] = useState("");

  const [form] = Form.useForm();
  const [openHuy, setOpenHuy] = useState(false);

  const maNV = localStorage.getItem("maNV");
  const chucVu = localStorage.getItem("chucVu");

  console.log(chucVu);
  const navigate = useNavigate();
  const stompClient = useRef(null);
  const service = useMemo(() => new DonHangService(), []);
  const imgService = useMemo(() => new ImageService(), []);
  const phieuInService = useMemo(() => new PhieuInService(), []);

  useEffect(() => {
    const token = localStorage.getItem("token");

    const client = new Client({
      // Luôn tạo socket mới
      webSocketFactory: () => {
        const socket = new SockJS(API_SOCKET);

        socket.onclose = (e) => {
          console.log("Socket closed:", e);

          // Chỉ logout khi thực sự bị từ chối quyền
          if (e?.status === 403) {
            navigate("/login");
          }
        };

        return socket;
      },

      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },

      // Tự reconnect sau 5 giây
      reconnectDelay: 5000,

      // Heartbeat
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,

      onConnect: () => {
        console.log("STOMP Connected");

        client.subscribe("/topic/listDon", () => {
          loadData(pageRef.current);
        });

          client.subscribe(`/topic/donCTDuyet/${maNV}`, (message) => {
          const data = JSON.parse(message.body);
          setListCD(data);
          console.count("socket jobs", data);
          setCountCD(data.length);
        });
        getDHDUyet();
      },

      onDisconnect: () => {
        console.log("STOMP Disconnected");
      },

      onWebSocketClose: (event) => {
        console.log("WebSocket Closed:", event);
      },

      onWebSocketError: (event) => {
        console.error("WebSocket Error:", event);
      },

      onStompError: (frame) => {
        console.error("Broker Error:", frame);

        // Chỉ logout nếu backend báo Unauthorized
        if (
          frame?.headers?.message?.includes("401") ||
          frame?.headers?.message?.includes("403")
        ) {
          navigate("/login");
        }
      },
    });

    stompClient.current = client;
    client.activate();

    return () => {
      client.deactivate();
    };
  }, [maNV, navigate]);

  const updateList = useCallback((msg, setList, setCount) => {
    try {
      const newData = JSON.parse(msg.body);
      setList(newData);
      setCount(newData.length);
    } catch (err) {
      console.error("Lỗi cập nhật dữ liệu:", err);
    }
  }, []);

  const start = useMemo(() => {
    return moment("2026-05-01").format("YYYY-MM-DDTHH:mm:ss");
  }, []);

  const end = useMemo(() => {
    return moment().format("YYYY-MM-DDTHH:mm:ss");
  }, []);

  const loadData = async (newPage = 1) => {
    const data = { id: maNV, start, end };
    try {
        const res = await service.getDonHangQL(data, newPage - 1, 50);

        setListDon(res.data.content);
        setPage(res.data.number + 1);
        setCountDon(res.data.totalElements);
      
    } catch (error) {
      console.error(error);
    }
  };

  const getDHDUyet = () => {
    if (stompClient.current?.connected) {
      stompClient.current.publish({
        destination: "/app/getDonCTDuyet",
        body: maNV,
      });
    }
  };

  useEffect(() => {
    loadData();
  }, [maNV, chucVu, updateList, start, end]);

  const handlePageChange = (newPage) => {
    pageRef.current = newPage;
    setPage(newPage);
    loadData(newPage);
  };

  // useEffect(() => {
  //   const dataCD = listDon.filter(
  //     (item) => item.donHang?.trangThai === "CHO_DUYET",
  //   );
  //   setListCD(dataCD);
  //   setCountCD(dataCD.length);
  // }, [listDon, listPhieu]);

  const handleGuiPhieu = async (data) => {
    console.log("data gui phieu", data);

    await phieuInService
      .createPhieuIn(data)
      .then((res) => {
        if (res.status === 200) {
          toast.success("Gửi phiếu in thành công!");
        } else {
          toast.error("Gửi phiếu in thất bại!");
        }
      })
      .catch((err) => {
        console.error("Lỗi khi gửi phiếu in:", err);
        toast.error("Gửi phiếu in thất bại!");
      });
  };

  const showModalHuy = useCallback((id) => {
    setIdHuy(id);
    console.log("id huy: ", id);

    setOpenHuy(true);
  }, []);
  const closeModalHuy = useCallback(() => setOpenHuy(false), []);

  const handleDuyetSP = useCallback(
    (id) => {
      console.log(id);

      stompClient.current?.publish({
        destination: "/app/duyet-bill",
        body: JSON.stringify({ id, maNV }),
      });
      toast.success("Bạn đã duyệt đơn thành công!");
    },
    [maNV],
  );

  // const handleLamLai = useCallback(
  //   (data) => {
  //     console.log("handleLamLai data:", data);

  //     stompClient.current?.publish({
  //       destination: "/app/lamlai",
  //       body: JSON.stringify({ id: data.id, maNV }),
  //     });
  //   },
  //   [imgService, maNV],
  // );

  const handleHuyDon = useCallback(async () => {
    const lyDo = form.getFieldValue();
    try {
      const res = await service.huyDonHang({ id: idHuy, lyDo: lyDo.lyDo });
      toast[res.status === 200 ? "success" : "error"](
        res.status === 200
          ? "Hủy đơn hàng thành công"
          : "Hủy đơn hàng thất bại",
      );
    } catch {
      console.log("id Huy: ", idHuy);

      toast.error("Hủy đơn hàng thất bại");
    }
    closeModalHuy();
  }, [form, idHuy, service, closeModalHuy]);

  const handleXacNhan = useCallback(
    (item) => {
      console.log("item", item);
      try {
        stompClient.current?.publish({
          destination: "/app/xacNhanGui",
          body: JSON.stringify({ id: item.id, maNV }),
        });
        toast.success("Bạn đã xác nhận in phiếu thành công!");
      } catch (error) {
        console.log(error);
      }
    },
    [maNV],
  );

  const formatCurrency = useCallback(
    (amount) =>
      new Intl.NumberFormat("vi-VN", {
        style: "currency",
        currency: "VND",
      }).format(amount),
    [],
  );

  const tabLabels = useMemo(
    () => ({
      // tk: <span>Đơn chờ thiết kế {countTK > 0 && <Badge count={countTK} overflowCount={99} />}</span>,
      cd: (
        <span>
          Đơn chờ duyệt <Badge count={countCD} overflowCount={99} />
        </span>
      ),
      // xn: <span>Đơn chờ thanh toán {countXN > 0 && <Badge count={countXN} overflowCount={99} />}</span>,
      // ht: (
      //   <span>
      //     Đơn hoàn thành{" "}
      //     {countHT > 0 && <Badge count={countHT} overflowCount={99} />}
      //   </span>
      // ),
      // huy: (
      //   <span>
      //     Đơn bị hủy{" "}
      //     {countHuy > 0 && <Badge count={countHuy} overflowCount={99} />}
      //   </span>
      // ),
      phieu: <span>Danh sách đơn hàng </span>,
    }),
    [countCD, countDon, countPhieu],
  );

  const tabsItems = useMemo(
    () => [
      // { key: "1", label: tabLabels.tk, children: <DonHangTabsTK listTK={listTK} format={formatCurrency} /> },

      // { key: "3", label: tabLabels.xn, children: <DonHangTabsXN listXN={listXN} format={formatCurrency} showModalHuy={showModalHuy} /> },
      {
        key: "1",
        label: tabLabels.phieu,
        children: (
          <DonGuiPhieu
            listGuiPhieu={listDon}
            format={formatCurrency}
            handleGuiPhieu={handleGuiPhieu}
            handleXacNhan={handleXacNhan}
            handleCancel={closeModalHuy}
            openHuy={openHuy}
            setOpenHuy={showModalHuy}
            handlePageChange={handlePageChange}
            total={countDon}
            page={page}
          />
        ),
      },
      {
        key: "2",
        label: tabLabels.cd,
        children: (
          <DonHangTabsCD
            listCD={listCD}
            format={formatCurrency}
            handleDuyetSP={handleDuyetSP}
            handleTraCuu={() => handleTraCuu}
            showModalHuy={showModalHuy}
          />
        ),
      },
      // {
      //   key: "5",
      //   label: tabLabels.ht,
      //   children: (
      //     <DonHangtabsHT
      //       listHT={listHT}
      //       format={formatCurrency}
      //       showModalHuy={showModalHuy}
      //     />
      //   ),
      // },
      // {
      //   key: "6",
      //   label: tabLabels.huy,
      //   children: <DonHangTabsHuy listHuy={listHuy} format={formatCurrency} />,
      // },
    ],
    [
      tabLabels,
      listDon,
      listPhieu,
      formatCurrency,
      // handleLamLai,
      handleDuyetSP,
      showModalHuy,
    ],
  );

  const handleTraCuu = (value) => {
    navigate("/tra-cuu-don-hang", {
      state: { value },
    });
  };

  return (
    <>
      <Tabs type="card" defaultActiveKey="1" items={tabsItems} />
      <ModalHuyDon
        openHuy={openHuy}
        onCancel={closeModalHuy}
        onComfirm={handleHuyDon}
        form={form}
      />
    </>
  );
};

export default DonHangList;
