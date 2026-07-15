import { Timeline } from "antd";
import TimelineItem from "./TimelineItem";
import { getStatusColor, STATUS } from "./status.utils";

const ProductionTimeline = ({ data = [], isCustomer = true }) => {
  console.log(data);
  
  const items = data.map((cd) => ({
    color: getStatusColor(cd.trangThai),
    
    // highlight step đang làm
    dot:
      cd.trangThai === "DANG_SAN_XUAT" ? (
        <span style={{ color: "#1677ff", fontSize: 18 }}>●</span>
      ) : undefined,

    children: (
      <TimelineItem item={cd} isCustomer={isCustomer} />
    ),
  }));
  console.log(items);
  

  return <Timeline mode="left" items={items} />;
};

export default ProductionTimeline;