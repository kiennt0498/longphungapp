

export const getStatusColor = (status) => {
  switch (status) {
    case "DA_GIAO":
      return "green";
    case "DANG_SAN_XUAT":
      return "blue";
    default:
      return "gray";
  }
};

export const getStatusText = (status) => {
  switch (status) {
    case "DA_GIAO":
      return "Hoàn thành";
    case "DANG_SAN_XUAT":
      return "Đang thực hiện";
    default:
      return "Chưa bắt đầu";
  }
};