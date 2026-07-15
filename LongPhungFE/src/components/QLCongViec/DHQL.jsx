import { Card, Drawer, List, Modal, Pagination, Spin, Typography } from "antd";
import DHCTCard from "./DHCTCard";
import { useEffect, useMemo, useState } from "react";
import ProductionTimeline from "../traCuu/ProductionTimeline";

const DHQL = ({
  listNhan,
  handleNhanViec,
  setNewTask,
  page,
  total,
  handleChangePage,
  dataCT,
  loading,
  onSearch
}) => {
  const { Text } = Typography;
  const WHITE_HOURS = 5;
  const YELLOW_HOURS = 9;

  const [now, setNow] = useState(Date.now());
  const [isOpenDrawn,setIsOpenDrawn] = useState(false);

  console.log("loading",loading);
  

  useEffect(() => {
    const timer = setInterval(
      () => {
        setNow(Date.now());
      },
      60 * 60 * 1000,
    ); // 1 giờ cập nhật một lần

    return () => clearInterval(timer);
  }, []);

  console.log("DHQL data: ",listNhan);
  

  const getBackgroundColor = (createdAt, capToc) => {
    if (capToc) return "#ffb4b4";

    const hours = (now - new Date(createdAt).getTime()) / (1000 * 60 * 60);

    if (hours < WHITE_HOURS) return "#ffffff";
    if (hours < YELLOW_HOURS) return "#ffe5b4";

    return "#ffb4b4";
  };

  // Sort theo thời gian còn lại
  const sortedList = useMemo(() => {
    const arr = [...listNhan];

    arr.sort((a, b) => {
      if (a.capToc !== b.capToc) {
        return Number(b.capToc) - Number(a.capToc);
      }

      return b.ngayUpdate - a.ngayUpdate;
    });

    return arr;
  }, [listNhan]);



const finalList = useMemo(() => {
  return sortedList
    .map((job) => ({
      ...job,
      soGio: job.ngayUpdate
        ? Math.floor(
            (now - new Date(job.ngayUpdate).getTime()) / (1000 * 60 * 60)
          )
        : null,
    }));
}, [sortedList, now]);




  useEffect(() => {
    setNewTask(finalList.length);
  }, [finalList, setNewTask]);

const showDrawn = async (value) => {
  setIsOpenDrawn(true);

  try {
    await onSearch(value);
  } catch (e) {
    console.error(e);
  }
};


  return (
    <>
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
        dataSource={finalList}
        renderItem={(i) => (
          <List.Item key={i.id}>
            <DHCTCard
              item={i}
              bgColor={getBackgroundColor(i.ngayUpdate, i.capToc)}
              showButton={true}
              onButtonClick={() => showDrawn(i.maDonHang)}
              textButton="Xem chi tiết"
              showButton2={false}
              showButton3={false}
              showTime={true}
            />
          </List.Item>
        )}
      />
      <Pagination
        align="center"
        defaultCurrent={page}
        pageSize={50}
        total={total}
        onChange={(page) => handleChangePage(page)}
        showSizeChanger={false}
      />

      <Drawer title="Công đoạn sản xuất" open={isOpenDrawn} onClose={()=>setIsOpenDrawn(false)}  footer={null}>
        <Card  bodyStyle={{ padding: "3%" }}>
            <Spin spinning={loading}>
              <ProductionTimeline data={dataCT} isCustomer />
            </Spin>
          </Card>
      </Drawer>
    </>
  );
};

export default DHQL;
