import React, { useState } from "react";
import { Select } from "antd";
import { QuyTrinhCore } from "./QuyTrinhCore";

export const QuyTrinhBuilder = ({ congDoan, onChange }) => {
  const [value, setValue] = useState([]);
  const [cache, setCache] = useState({});

  const handleLoaiChange = (loai) => {
    if (cache[loai]) {
      setValue(cache[loai]);
      onChange(cache[loai]);
      return;
    }

    const mapDefault = {
      1: [2, 31, 53],
      2: [2, 31, 33],
    };

    const ids = mapDefault[loai] || [];

    const newQT = ids
      .map((id) => congDoan.find((i) => i.id === id))
      .filter(Boolean);

    const normalized = newQT.map((i, idx) => ({ ...i, thuTu: idx + 1 }));

    setValue(normalized);
    setCache((prev) => ({ ...prev, [loai]: normalized }));
    onChange(normalized);
  };

  return (
    <>
      <Select
        placeholder="Chọn loại sản phẩm"
        onChange={handleLoaiChange}
        options={[
          { value: 1, label: "Loại 1" },
          { value: 2, label: "Loại 2" },
        ]}
      />

      <QuyTrinhCore
        congDoan={congDoan}
        value={value}
        onChange={(val) => {
          setValue(val);
          onChange(val);
        }}
      />
    </>
  );
};