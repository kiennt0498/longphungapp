import React, { useMemo } from "react";
import { List } from "antd";
import JobCard from "../common/JobCard";


const DuyetCV = ({ listDuyet,handHoanDon, handleLamLai }) => {
  console.log("listDuyet", listDuyet);

    const getBackgroundColor = (createdAt, capToc) => {
    if (capToc) return "#ffb4b4"; // 🔴 đỏ rõ (antd red)
  
    const totalMs = 24 * 60 * 60 * 1000;
    const elapsed = Date.now() - new Date(createdAt).getTime();
    const ratio = Math.min(elapsed / totalMs, 1);
  
    if (ratio < 0.5) return "#ffffff";
    if (ratio < 0.8) return "#ffe5b4";
    return "#ffb4b4";
  };
  
    // Tính giờ còn lại
    const getRemainingHours = (createdAt) => {
      const deadline = new Date(createdAt).getTime() + 24 * 60 * 60 * 1000;
      return (deadline - Date.now()) / (1000 * 60 * 60);
    };
  
    // Sort theo thời gian còn lại
    const sortedList = useMemo(() => {
    return [...listDuyet].sort((a, b) => {
      // ✅ Ưu tiên capToc trước
      if (a.capToc !== b.capToc) {
        return b.capToc - a.capToc; // true lên trước
      }
  
      // ✅ Nếu cùng capToc → sort theo thời gian
      return getRemainingHours(a.ngayTao) - getRemainingHours(b.ngayTao);
    });
  }, [listDuyet]);

  return (
    <List
      name="CongViec"
      grid={{
        gutter: 16,
        xs: 1, // mobile: 1 cột
        sm: 2, // tablet nhỏ: 2 cột
        md: 2, // tablet lớn: 2 cột
        lg: 3, // desktop: 3 cột
        xl: 3,
        xxl: 4,
      }}
      dataSource={sortedList}
      renderItem={(i) => (
        <List.Item key={i.id}>
          <JobCard
              showTime={false}
              bgColor={getBackgroundColor(i.ngayTao, i.capToc)}
              item={i}
              showButton={false}
              onButtonClick={handleLamLai}
              onButtonClick2={handHoanDon}
              textButton="Trả lại công việc"
              textButton2="Bàn giao công việc"
              showButton2={true}
            />
        </List.Item>
      )}
    />
  );
};

export default DuyetCV;
