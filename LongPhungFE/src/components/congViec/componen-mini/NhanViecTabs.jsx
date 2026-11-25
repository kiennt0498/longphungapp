import { Badge, Tabs } from "antd";
import { IoBriefcaseOutline } from "react-icons/io5";
import NhanCV from "../NhanCV";
import { CiClock2, CiInboxIn } from "react-icons/ci";
import DaNhanCV from "../DaNhanCV";
import DuyetCV from "../DuyetCV";
import { FiCheckCircle } from "react-icons/fi";
import HoanThanhCV from "../HoanThanhCV";

const NhanViecTabs = ({
  listNhan,
  listDaNhan,
  listDuyet,
  listHoanThanh,
  newTask,
  setNewTask,
  newTaskNhan,
  newTaskDuyet,
  newTaskCompleted,
  onNhanViec,
  onNopViec,
  onHoanDon,
  isModalOpen,
  setIsUpload,
  setFileUp,
  onTabClick,
  page,
  total,
  handleChangePage,
  listCongDoan,
  loadingNhanId,
  loadingNopId,
}) => {
  const items = [
    {
      key: "1",
      icon: <IoBriefcaseOutline />,
      label: (
        <span>
          Đơn hàng có thể nhận{" "}
          {newTask > 0 && <Badge count={newTask} />}
        </span>
      ),
      children: (
        <NhanCV
          listNhan={listNhan}
          listCongDoan={listCongDoan}
          handleNhanViec={onNhanViec}
          loadingNhanId={loadingNhanId}
          setNewTask={setNewTask}
          page={page}
          total={total}
          handleChangePage={handleChangePage}
        />
      ),
    },
    {
      key: "2",
      icon: <CiInboxIn />,
      label: (
        <span>
          Đơn hàng đang làm{" "}
          {newTaskNhan > 0 && <Badge count={newTaskNhan} />}
        </span>
      ),
      children: (
        <DaNhanCV
          listDaNhan={listDaNhan}
          handleNopViec={onNopViec}
          loadingNopId={loadingNopId}
          handHoanDon={onHoanDon}
          isModalOpen={isModalOpen}
          setIsUpload={setIsUpload}
          setFileUp={setFileUp}
        />
      ),
    },
    // {
    //   key: "3",
    //   icon: <CiClock2 />,
    //   label: (
    //     <span>
    //       Đơn hàng bàn giao{" "}
    //       {newTaskDuyet > 0 && <Badge count={newTaskDuyet} />}
    //     </span>
    //   ),
    //   children: <DuyetCV listDuyet={listDuyet} handHoanDon={onHoanDon}/>,
    // },
    {
      key: "4",
      icon: <FiCheckCircle />,
      label: "Việc đã hoàn thành",
      children: <HoanThanhCV listHoanThanh={listHoanThanh} />,
    },
  ];

  return (
    <Tabs
      type="card"
      defaultActiveKey="1"
      items={items}
      onTabClick={onTabClick}
    />
  );
};

export default NhanViecTabs;