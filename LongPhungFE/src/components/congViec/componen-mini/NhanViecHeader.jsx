import { Button, Col, FloatButton, Input, Row, Select, Space } from "antd";
import { useEffect, useMemo, useState } from "react";
import { FaSearch } from "react-icons/fa";
import { MdOutlineQrCodeScanner } from "react-icons/md";

const NhanViecHeader = ({
  onScanClick,
  listCongDoan,
  selectedCongDoan,
  setSelectedCongDoan,
  onFilter,
}) => {
  

  const dataSelect = useMemo(
    () =>
      listCongDoan.map((item) => ({
        value: item.id,
        label: item.tenCongDoan,
      })),
    [listCongDoan],
  );

  console.log("listCongDoan", listCongDoan);
  console.log("dataSelect", dataSelect);

  const [isNearBottom, setIsNearBottom] = useState(false);

  useEffect(() => {
    const handleScroll = () => {
      const scrollPosition = window.innerHeight + window.scrollY;
      const pageHeight = document.documentElement.scrollHeight;

      setIsNearBottom(scrollPosition >= pageHeight - 200);
    };

    window.addEventListener("scroll", handleScroll);
    handleScroll();

    return () => window.removeEventListener("scroll", handleScroll);
  }, []);

  return (
    <>
      <Row gutter={[8, 8]} align="middle" style={{ marginBottom: 12 }}>
        <Col xs={24} sm={24}>
          <Space.Compact style={{ width: "100%" }}>
            <Select
              showSearch
              allowClear
              optionFilterProp="label"
              placeholder="Chọn công đoạn"
              options={dataSelect}
              value={selectedCongDoan}
              onChange={setSelectedCongDoan}
              style={{ width: "100%" }}
            />

            <Button type="primary" onClick={onFilter}>
              Lọc
            </Button>
          </Space.Compact>
        </Col>
      </Row>
      {isNearBottom ? (
        <FloatButton
          type="primary"
          icon={<MdOutlineQrCodeScanner />}
          onClick={onScanClick}
        />
      ) : (
        <Button
          type="primary"
          icon={<MdOutlineQrCodeScanner />}
          onClick={onScanClick}
          style={{
            position: "fixed",
            bottom: 24,
            left: "50%",
            transform: "translateX(-50%)",
            width: "min(500px, 90vw)",
            height: 50,
            zIndex: 1000,
          }}
        >
          Quét QR
        </Button>
      )}
    </>
  );
};

export default NhanViecHeader;

//
