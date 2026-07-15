import { toast } from "react-toastify";

export const useNhanViec = (stompClient, maNV) => {
  const handleNhanViec = (data) => {
    const id = data.id || data;

    stompClient.current?.publish({
      destination: "/app/nhan",
      body: JSON.stringify({ id, maNV }),
    });

    toast.success("Bạn đã nhận việc thành công!");
  };

  const handleNopViec = (data, fileUp, ...setState) => {
    const id = data.id || data; // Lấy id từ data
        if (stompClient.current) {
          stompClient.current.publish({
            destination: "/app/nopcv",
            body: JSON.stringify({ id, maNV }),
          });
          toast.success("Bạn đã nộp việc thành công!");
        }
  };

  const handHoanDon = (values) => {
    stompClient.current?.publish({
      destination: "/app/hoandon",
      body: JSON.stringify({
        id: values.id,
        maNV: values?.nhanVien?.id,
        soLuongHoan: 0,
      }),
    });
    toast.success("Bạn đã hoàn đơn thành công!");
  };

  return {
    handleNhanViec,
    handleNopViec,
    handHoanDon,
  };
};