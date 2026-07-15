import {
  Button,
  Card,
  Col,
  List,
  message,
  Pagination,
  Row,
  Tag,
  Typography,
} from "antd";
import { IoBriefcaseOutline } from "react-icons/io5";
import { CiClock2, CiInboxIn } from "react-icons/ci";
import { FiCheckCircle } from "react-icons/fi";
import React, { useEffect, useMemo, useRef, useState } from "react";
import axios from "axios";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import { toast } from "react-toastify";
import { API_FILE, API_SOCKET } from "../../services/constans";
import { formatDate } from "../../helpers/formatData";
import JobCard from "../common/JobCard";

const NhanCV = ({
  listNhan,
  handleNhanViec,
  setNewTask,
  page,
  total,
  handleChangePage,

}) => {
  const { Text } = Typography;
  const WHITE_HOURS = 5;
  const YELLOW_HOURS = 9;

  const [now, setNow] = useState(Date.now());

  useEffect(() => {
    const timer = setInterval(
      () => {
        setNow(Date.now());
      },
      60 * 60 * 1000,
    ); // 1 giờ cập nhật một lần

    return () => clearInterval(timer);
  }, []);

const getBackgroundColor = (soGio, capToc) => {
  if (capToc) return "#ffb4b4";

  if (soGio < WHITE_HOURS) return "#ffffff";
  if (soGio < YELLOW_HOURS) return "#ffe5b4";

  return "#ffb4b4";
};

const finalList = useMemo(() => {
  return listNhan
    .filter((job) => !job.nhanVien)
    .map((job) => {
      const time = job.ngayNhan || job.ngayTao;

      return {
        ...job,
        soGio: Math.floor(
          (now - new Date(time).getTime()) / (1000 * 60 * 60)
        ),
      };
    })
    .sort((a, b) => {
      if (a.capToc !== b.capToc) {
        return Number(b.capToc) - Number(a.capToc);
      }

      return b.soGio - a.soGio;
    });
}, [listNhan, now]);

console.log("list nhan", listNhan);


  useEffect(() => {
    setNewTask(finalList.length);
  }, [finalList, setNewTask]);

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
            <JobCard
              item={i}
              bgColor={getBackgroundColor(i.soGio, i.capToc)}
              showButton={false}
              onButtonClick={handleNhanViec}
              textButton="Nhận đơn hàng"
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
    </>
  );
};

export default NhanCV;
