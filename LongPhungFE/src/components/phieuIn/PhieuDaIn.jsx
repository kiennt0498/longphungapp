import { Card, List, Row, Typography } from 'antd'
import React from 'react'
import OrderCard from '../common/OrderCard'
import { formatDate } from '../../helpers/formatData';

export default function PhieuDaIn({phieuHT,  bgColor}) {
  const { Text } = Typography;
  console.log(phieuHT);
  
  return (
    <List
        grid={{ gutter: 16, column: 4 }}
        dataSource={phieuHT}
        renderItem={(i) => (
          <List.Item key={i.id}>
            <Card
              title={
                <div style={{ textAlign: "center", width: "100%" }}>
                  <Text>{i.maSanXuat}</Text>
                </div>
              }
              bodyStyle={{ padding: "5%" }}
            >
              <Text strong>Tên sản phẩm: </Text>
              <Text>{i.sanPham.tenSP}</Text> <br />
              <Text strong>Ngày gửi: </Text>
              <Text>{formatDate(i.ngayGui)}</Text> <br />
              <Text strong>Ngày in: </Text>
              <Text>{formatDate(i.ngayInPhieu)}</Text>
            </Card>
          </List.Item>
        )}
      />
  )
}
