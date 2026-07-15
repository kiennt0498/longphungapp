import dayjs from "dayjs";
import utc from "dayjs/plugin/utc";
import timezone from "dayjs/plugin/timezone";

dayjs.extend(utc);
dayjs.extend(timezone);

export const formatTimeRange = (start, end) => {
  if (!start) return "-";

  const format = (time) =>
    dayjs.utc(time).tz("Asia/Ho_Chi_Minh").format("HH:mm DD/MM/YYYY");

  return end
    ? `${format(start)} → ${format(end)}`
    : format(start);
};

export const maskPhone = (phone) => {
  if (!phone) return "-";
  return phone.slice(0, 3) + "***" + phone.slice(-2);
};