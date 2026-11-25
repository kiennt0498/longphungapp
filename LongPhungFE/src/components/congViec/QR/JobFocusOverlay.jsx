import { Modal } from "antd";
import { useEffect, useMemo, useState } from "react";
import JobCard from "../../common/JobCard";

const JobFocusOverlay = ({
  visible,
  jobs,
  scannedMa,
  onClose,
  handleNopViec,
  handHoanDon,
  handleNhanViec,
  loadingNhanId,
  loadingNopId,
}) => {
  const maNV = localStorage.getItem("maNV");

  const [errorModal, setErrorModal] = useState({
    open: false,
    title: "",
    message: "",
  });

  // =========================
  // DERIVED DATA (KHÔNG STATE)
  // =========================
  const data = jobs || {};

  console.log(jobs);
  

  const hasAssignee = !!data?.nhanVien;

  const isOwner =
    data?.nhanVien?.id?.trim()?.toUpperCase() ===
    maNV?.trim()?.toUpperCase();

  const isTakenByOther = hasAssignee && !isOwner;

  const status = data?.trangThai;

  // =========================
  // HANDLE STATUS SIDE EFFECT
  // =========================
  useEffect(() => {
    if (!jobs?.status) return;

    switch (jobs.status) {
      case "OK":
        setErrorModal({ open: false, title: "", message: "" });
        break;

      case "COMPLETED":
        setErrorModal({
          open: true,
          title: "Đơn hàng đã hoàn thành",
          message: jobs.message,
        });
        break;

      case "DATA_ERROR":
        setErrorModal({
          open: true,
          title: "Lỗi dữ liệu công việc",
          message: jobs.message,
        });
        break;

      default:
        setErrorModal({
          open: true,
          title: "Trạng thái không xác định",
          message: "Vui lòng báo IT kiểm tra QR scan API",
        });
        break;
    }
  }, [jobs]);

  // =========================
  // BACKGROUND COLOR
  // =========================
  const getBackgroundColor = (createdAt) => {
    if (!createdAt) return "#ffffff";

    const totalMs = 24 * 60 * 60 * 1000;
    const elapsed = Date.now() - new Date(createdAt).getTime();
    const ratio = Math.min(elapsed / totalMs, 1);

    if (ratio < 0.5) return "#ffffff";
    if (ratio < 0.8) return "#ffe5b4";
    return "#ffb4b4";
  };

  // =========================
  // ACTIONS MAP
  // =========================
  const ACTIONS = (jobsData) => ({
    CHO_NHAN_DON: {
      textButton: "Nhận việc",
      loadingBtn1: Number(loadingNhanId) === Number(jobsData.id),
      onButtonClick: () => {
        handleNhanViec(jobsData, () => {
          onClose();
        });
      },
      showButton: true,
      showButton2: false,
    },

    DANG_SAN_XUAT: {
      textButton: "Đã làm xong",
      loadingBtn1: Number(loadingNopId) === Number(jobsData.id),
      onButtonClick: () => {
        handleNopViec(jobsData, () => {
          onClose();
        });
      },
      showButton: true,
      showButton2: false,
    },
  });

  // =========================
  // CARD PROPS (MEMO OPTIONAL)
  // =========================

  const cardProps = useMemo(() => {
    const jobsData = data?.data ?? {};

    let props = {
      item: jobsData,
      showTime: true,
      showButton: false,
      showButton2: false,
    };

    // Nếu DANG_SAN_XUAT nhưng là việc của người khác
    if (
      jobsData.trangThai === "DANG_SAN_XUAT" &&
      isTakenByOther
    ) {
      return props;
    }

    const action = ACTIONS(jobsData)[jobsData.trangThai];

    if (action) {
      props = {
        ...props,
        ...action,
      };
    }

    return props;
  }, [data, isTakenByOther, loadingNhanId, loadingNopId]);

  // =========================
  // RENDER
  // =========================
  return (
    <>
      {/* MAIN MODAL */}
      <Modal
        title={`Mã QR: ${scannedMa}`}
        open={visible}
        onCancel={onClose}
        footer={null}
      >
        {errorModal.open ? (
          <div style={{ padding: 12 }}>
            <h3>{errorModal.title}</h3>
            <strong>{errorModal.message}</strong>
          </div>
        ) : (
          <JobCard {...cardProps} />
        )}
      </Modal>
    </>
  );
};

export default JobFocusOverlay;