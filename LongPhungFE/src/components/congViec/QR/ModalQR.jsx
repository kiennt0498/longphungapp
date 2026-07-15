import { Modal } from "antd";
import { useQrScanner } from "./useQrScanner";

const ModalQR = ({ isModalOpen, handleCancel, onScan }) => {
  useQrScanner({
    enabled: isModalOpen,
    onScan: (data) => {
      onScan?.(data);
      handleCancel(); // auto đóng modal sau scan
    },
  });

  return (
    <Modal
      title="Quét QR"
      open={isModalOpen}
      onCancel={handleCancel}
      footer={null}
      destroyOnClose
    >
      <div id="qr-reader" style={{ width: "100%" }} />
    </Modal>
  );
};

export default ModalQR;