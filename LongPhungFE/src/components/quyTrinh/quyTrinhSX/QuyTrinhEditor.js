import React, { useMemo, useState } from "react";
import { Card, Input, List, Typography } from "antd";
import { DndContext, closestCenter } from "@dnd-kit/core";
import { MdChangeCircle } from "react-icons/md";
import {
  SortableContext,
  verticalListSortingStrategy,
  useSortable,
  arrayMove,
} from "@dnd-kit/sortable";
import { CSS } from "@dnd-kit/utilities";

const SortableItem = ({ item }) => {
  const { attributes, listeners, setNodeRef, transform, transition } =
    useSortable({ id: item.congDoanId });

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
    padding: 8,
    border: "1px solid #ddd",
    marginBottom: 8,
    background: "#fff",
    cursor: "grab",
  };

  return (
    <div ref={setNodeRef} style={style} {...attributes} {...listeners}>
      {item.tenCongDoan}
    </div>
  );
};

export const QuyTrinhEditor = ({ value = [], onChange, options = [] }) => {
  const [keyword, setKeyword] = useState(""); // ✅ chỉ UI state

  const selectedIds = useMemo(
    () => value.map((item) => item.congDoanId),
    [value],
  );

  const filteredOptions = useMemo(() => {
    if (!keyword) return options;

    const lower = keyword.toLowerCase();
    return options.filter((item) =>
      item.tenCongDoan?.toLowerCase().includes(lower),
    );
  }, [options, keyword]);

  // 👉 thêm công đoạn từ list trái
  const handleAdd = (cd) => {
    if (selectedIds.includes(cd.id)) return;

    const newList = [
      ...value,
      {
        congDoanId: cd.id,
        tenCongDoan: cd.tenCongDoan,
        thuTu: value.length + 1,
      },
    ];

    onChange?.(newList); // ✅ ONLY source of truth
  };

  const handleRemove = (id) => {
    const newList = value
      .filter((i) => i.congDoanId !== id)
      .map((item, index) => ({
        ...item,
        thuTu: index + 1,
      }));

    onChange?.(newList);
  };

  // 👉 drag end
  const handleDragEnd = (event) => {
    const { active, over } = event;
    if (!over || active.id === over.id) return;

    const oldIndex = value.findIndex((i) => i.congDoanId === active.id);
    const newIndex = value.findIndex((i) => i.congDoanId === over.id);

    const newList = arrayMove(value, oldIndex, newIndex).map((item, index) => ({
      ...item,
      thuTu: index + 1,
    }));

    onChange?.(newList);
  };

  // 👉 remove

  const highlight = (text) => {
    if (!keyword) return text;

    const regex = new RegExp(`(${keyword})`, "gi");
    const parts = text.split(regex);

    return parts.map((part, index) =>
      part.toLowerCase() === keyword.toLowerCase() ? (
        <span key={index} style={{ background: "yellow" }}>
          {part}
        </span>
      ) : (
        part
      ),
    );
  };

  return (
    <div style={{ display: "flex", gap: 16 }}>
      {/* LEFT: danh sách tất cả công đoạn */}
      <Card title="Danh sách công đoạn" style={{ width: "50%" }}>
        {/* sticky search */}
        <div
          style={{
            position: "sticky",
            top: 0,
            zIndex: 1,
            background: "#fff",
            paddingBottom: 8,
          }}
        >
          <Input
            placeholder="Tìm công đoạn..."
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            allowClear
            onClick={(e) => e.stopPropagation()}
          />
        </div>

        <div style={{ maxHeight: 500, overflow: "auto" }}>
          <List
            dataSource={filteredOptions}
            renderItem={(item) => {
              const disabled = selectedIds.includes(item.id);

              return (
                <List.Item
                  style={{
                    opacity: disabled ? 0.5 : 1,
                    cursor: disabled ? "not-allowed" : "pointer",
                    paddingLeft: 8,
                  }}
                  onClick={() => handleAdd(item)}
                >
                  {highlight(item.tenCongDoan)}
                </List.Item>
              );
            }}
          />
        </div>
      </Card>

      {/* RIGHT: danh sách đã chọn (drag) */}
      <Card
        title="Quy trình đã chọn"
        style={{
          width: "50%",
          maxHeight: 600,
          overflow: "auto",
          padding: "3px",
        }}
      >
        <DndContext
          collisionDetection={closestCenter}
          onDragEnd={handleDragEnd}
        >
          <SortableContext
            items={value.map((i) => i.congDoanId)}
            strategy={verticalListSortingStrategy}
          >
            {value.map((item) => (
              <div key={item.congDoanId} style={{ position: "relative"}}>
                <SortableItem item={item}/>
                <Typography.Text
                  type="danger"
                  style={{
                    position: "absolute",
                    right: 8,
                    top: 8,
                    cursor: "pointer",
                  }}
                  onClick={() => handleRemove(item.congDoanId)}
                >
                  <MdChangeCircle />
                </Typography.Text>
              </div>
            ))}
          </SortableContext>
        </DndContext>
      </Card>
    </div>
  );
};
