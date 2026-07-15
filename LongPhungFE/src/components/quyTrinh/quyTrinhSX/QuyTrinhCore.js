import React, { useMemo } from "react";
import { Table } from "antd";
import {
  DndContext,
  PointerSensor,
  useSensor,
  useSensors,
} from "@dnd-kit/core";
import { restrictToVerticalAxis } from "@dnd-kit/modifiers";
import {
  arrayMove,
  SortableContext,
  useSortable,
  verticalListSortingStrategy,
} from "@dnd-kit/sortable";
import { CSS } from "@dnd-kit/utilities";

export const QuyTrinhCore = ({ congDoan, value = [], onChange }) => {

  const sensors = useSensors(useSensor(PointerSensor));

  const availableData = useMemo(() => {
    return congDoan.map((item) => ({
      ...item,
      disabled: value.some((q) => q.id === item.id),
    }));
  }, [congDoan, value]);

  const RowDR = (props) => {
    const { attributes, listeners, setNodeRef, transform, transition } =
      useSortable({ id: props["data-row-key"] });

    const style = {
      ...props.style,
      transform: CSS.Translate.toString(transform),
      transition,
      cursor: "move",
    };

    return (
      <tr
        {...props}
        ref={setNodeRef}
        style={style}
        {...attributes}
        {...listeners}
      />
    );
  };
  const handleChange = (list) => {
    onChange(list.map((item, idx) => ({ ...item, thuTu: idx + 1 })));
  };

  const onDragEnd = ({ active, over }) => {
    if (!over) return;

    const activeIndex = value.findIndex((i) => i.id === active.id);
    const overIndex = value.findIndex((i) => i.id === over.id);

    if (activeIndex !== -1 && overIndex !== -1) {
      handleChange(arrayMove(value, activeIndex, overIndex));
      return;
    }

    const item = congDoan.find((i) => i.id === active.id);
    if (!item) return;

    if (!value.some((q) => q.id === item.id)) {
      handleChange([...value, item]);
    }
  };

  return (
    <DndContext
      sensors={sensors}
      modifiers={[restrictToVerticalAxis]}
      onDragEnd={onDragEnd}
    >
      <SortableContext
        items={value.map((i) => i.id)}
        strategy={verticalListSortingStrategy}
      >
        <Table
          components={{ body: { row: RowDR } }}
          rowKey="id"
          dataSource={value}
          pagination={false}
          columns={[
            { title: "Thứ tự", render: (_, __, i) => i + 1 },
            { title: "Công đoạn", dataIndex: "tenCongDoan" },
          ]}
          onRow={(record) => ({ "data-row-key": record.id })}
        />
      </SortableContext>
    </DndContext>
  );
};