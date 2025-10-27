import { useState } from 'react';
import React from 'react';
import { Card, Row, Col, Typography, Button, Space, Tag, Input, Select, Tabs, List, Avatar } from 'antd';
import { SoundOutlined, StarOutlined, StarFilled, SearchOutlined, BookOutlined, FilterOutlined } from '@ant-design/icons';

const { Title, Text } = Typography;
const { TabPane } = Tabs;

interface Vocabulary {
  id: number;
  korean: string;
  romanization: string;
  english: string;
  partOfSpeech: string;
  example: string;
  exampleTranslation: string;
  category: string;
  isFavorite: boolean;
  image?: string;
}

const VocabularyList = () => {
  const [searchText, setSearchText] = useState('');
  const [filterCategory, setFilterCategory] = useState<string>('all');
  const [activeTab, setActiveTab] = useState('all');
  const [favorites, setFavorites] = useState<number[]>([1, 3, 5]);

  const vocabularyData: Vocabulary[] = [
    {
      id: 1,
      korean: '안녕하세요',
      romanization: 'annyeonghaseyo',
      english: 'Hello (formal)',
      partOfSpeech: 'Greeting',
      example: '안녕하세요, 저는 민수입니다.',
      exampleTranslation: 'Hello, I am Minsu.',
      category: 'Greetings',
      isFavorite: true,
      image: 'https://images.unsplash.com/photo-1582610116397-edb318620f90?w=100',
    },
    {
      id: 2,
      korean: '감사합니다',
      romanization: 'gamsahamnida',
      english: 'Thank you (formal)',
      partOfSpeech: 'Expression',
      example: '도와주셔서 감사합니다.',
      exampleTranslation: 'Thank you for helping me.',
      category: 'Greetings',
      isFavorite: false,
      image: 'https://images.unsplash.com/photo-1591035897819-f4bdf739f446?w=100',
    },
    {
      id: 3,
      korean: '가족',
      romanization: 'gajok',
      english: 'Family',
      partOfSpeech: 'Noun',
      example: '저의 가족은 네 명입니다.',
      exampleTranslation: 'My family has four members.',
      category: 'Family',
      isFavorite: true,
      image: 'https://images.unsplash.com/photo-1511895426328-dc8714191300?w=100',
    },
    {
      id: 4,
      korean: '어머니',
      romanization: 'eomeoni',
      english: 'Mother',
      partOfSpeech: 'Noun',
      example: '어머니는 요리를 잘하세요.',
      exampleTranslation: 'My mother cooks well.',
      category: 'Family',
      isFavorite: false,
      image: 'https://images.unsplash.com/photo-1489710437720-ebb67ec84dd2?w=100',
    },
    {
      id: 5,
      korean: '학교',
      romanization: 'hakgyo',
      english: 'School',
      partOfSpeech: 'Noun',
      example: '저는 학교에 갑니다.',
      exampleTranslation: 'I go to school.',
      category: 'Places',
      isFavorite: true,
      image: 'https://images.unsplash.com/photo-1523050854058-8df90110c9f1?w=100',
    },
    {
      id: 6,
      korean: '음식',
      romanization: 'eumsik',
      english: 'Food',
      partOfSpeech: 'Noun',
      example: '한국 음식을 좋아해요.',
      exampleTranslation: 'I like Korean food.',
      category: 'Food',
      isFavorite: false,
      image: 'https://images.unsplash.com/photo-1504544750208-dc0358e63f7f?w=100',
    },
  ];

  const toggleFavorite = (id: number) => {
    if (favorites.includes(id)) {
      setFavorites(favorites.filter(fav => fav !== id));
    } else {
      setFavorites([...favorites, id]);
    }
  };

  const playAudio = (korean: string) => {
    // Placeholder for text-to-speech functionality
    console.log('Playing audio for:', korean);
  };

  const filteredVocabulary = vocabularyData.filter(vocab => {
    const matchesSearch =
      vocab.korean.includes(searchText) ||
      vocab.romanization.toLowerCase().includes(searchText.toLowerCase()) ||
      vocab.english.toLowerCase().includes(searchText.toLowerCase());

    const matchesCategory = filterCategory === 'all' || vocab.category === filterCategory;

    const matchesTab = activeTab === 'all' || (activeTab === 'favorites' && favorites.includes(vocab.id));

    return matchesSearch && matchesCategory && matchesTab;
  });

  return (
    <div style={{ padding: '32px', maxWidth: '1400px', margin: '0 auto' }}>
      {/* Header */}
      <Card
        style={{
          background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
          marginBottom: '32px',
          borderRadius: '16px',
          border: 'none',
          boxShadow: '0 4px 20px rgba(102, 126, 234, 0.3)',
        }}
        bodyStyle={{ padding: '32px' }}
      >
        <Row align="middle" justify="space-between">
          <Col>
            <Space direction="vertical" size={8}>
              <Title level={2} style={{ color: 'white', margin: 0 }}>
                Vocabulary List
              </Title>
              <Text style={{ color: 'rgba(255,255,255,0.9)', fontSize: '15px' }}>Lesson 3: Daily Routine • 일상 생활</Text>
            </Space>
          </Col>
          <Col>
            <Space size="large">
              <div style={{ textAlign: 'center' }}>
                <Title level={3} style={{ color: 'white', margin: 0 }}>
                  35
                </Title>
                <Text style={{ color: 'rgba(255,255,255,0.9)', fontSize: '13px' }}>Total Words</Text>
              </div>
              <div style={{ textAlign: 'center' }}>
                <Title level={3} style={{ color: 'white', margin: 0 }}>
                  {favorites.length}
                </Title>
                <Text style={{ color: 'rgba(255,255,255,0.9)', fontSize: '13px' }}>Favorites</Text>
              </div>
            </Space>
          </Col>
        </Row>
      </Card>

      {/* Filters */}
      <Card
        style={{
          marginBottom: '24px',
          borderRadius: '12px',
          border: 'none',
          boxShadow: '0 2px 8px rgba(0,0,0,0.06)',
        }}
        bodyStyle={{ padding: '20px' }}
      >
        <Row gutter={16} align="middle">
          <Col flex="auto">
            <Input
              size="large"
              placeholder="Search by Korean, Romanization, or English..."
              prefix={<SearchOutlined />}
              value={searchText}
              onChange={e => setSearchText(e.target.value)}
              style={{ borderRadius: '8px' }}
            />
          </Col>
          <Col>
            <Select size="large" value={filterCategory} onChange={setFilterCategory} style={{ width: 200 }} prefix={<FilterOutlined />}>
              <Select.Option value="all">All Categories</Select.Option>
              <Select.Option value="Greetings">Greetings</Select.Option>
              <Select.Option value="Family">Family</Select.Option>
              <Select.Option value="Places">Places</Select.Option>
              <Select.Option value="Food">Food</Select.Option>
            </Select>
          </Col>
        </Row>
      </Card>

      {/* Tabs */}
      <Card
        style={{
          borderRadius: '16px',
          border: 'none',
          boxShadow: '0 2px 12px rgba(0,0,0,0.08)',
        }}
        bodyStyle={{ padding: 0 }}
      >
        <Tabs activeKey={activeTab} onChange={setActiveTab} size="large" style={{ padding: '0 24px' }}>
          <TabPane
            tab={
              <Space>
                <BookOutlined />
                All Words ({vocabularyData.length})
              </Space>
            }
            key="all"
          >
            <VocabularyGrid
              vocabulary={filteredVocabulary}
              favorites={favorites}
              onToggleFavorite={toggleFavorite}
              onPlayAudio={playAudio}
            />
          </TabPane>
          <TabPane
            tab={
              <Space>
                <StarFilled />
                Favorites ({favorites.length})
              </Space>
            }
            key="favorites"
          >
            <VocabularyGrid
              vocabulary={filteredVocabulary}
              favorites={favorites}
              onToggleFavorite={toggleFavorite}
              onPlayAudio={playAudio}
            />
          </TabPane>
        </Tabs>
      </Card>
    </div>
  );
};

// Vocabulary Grid Component
const VocabularyGrid = ({
  vocabulary,
  favorites,
  onToggleFavorite,
  onPlayAudio,
}: {
  vocabulary: Vocabulary[];
  favorites: number[];
  onToggleFavorite: (id: number) => void;
  onPlayAudio: (korean: string) => void;
}) => {
  return (
    <List
      grid={{ gutter: 24, xs: 1, sm: 1, md: 2, lg: 2, xl: 2 }}
      dataSource={vocabulary}
      style={{ padding: '24px' }}
      renderItem={item => (
        <List.Item>
          <Card
            hoverable
            style={{
              borderRadius: '12px',
              border: '1px solid #f0f0f0',
              height: '100%',
            }}
            bodyStyle={{ padding: '20px' }}
          >
            <Row gutter={16} align="top">
              {/* Image */}
              {item.image && (
                <Col>
                  <Avatar src={item.image} size={80} shape="square" style={{ borderRadius: '8px' }} />
                </Col>
              )}

              <Col flex="auto">
                <Space direction="vertical" size={12} style={{ width: '100%' }}>
                  {/* Header with favorite */}
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                    <div style={{ flex: 1 }}>
                      <Space align="center">
                        <Title level={3} style={{ margin: 0, fontSize: '28px', color: '#667eea' }}>
                          {item.korean}
                        </Title>
                        <Button
                          type="text"
                          icon={<SoundOutlined />}
                          onClick={() => onPlayAudio(item.korean)}
                          style={{ color: '#667eea' }}
                        />
                      </Space>
                      <Text type="secondary" style={{ fontSize: '14px', display: 'block', marginTop: '4px' }}>
                        {item.romanization}
                      </Text>
                    </div>
                    <Button
                      type="text"
                      icon={favorites.includes(item.id) ? <StarFilled style={{ color: '#fadb14' }} /> : <StarOutlined />}
                      onClick={() => onToggleFavorite(item.id)}
                      size="large"
                    />
                  </div>

                  {/* Translation */}
                  <div>
                    <Text strong style={{ fontSize: '16px', display: 'block' }}>
                      {item.english}
                    </Text>
                    <Tag color="blue" style={{ marginTop: '8px' }}>
                      {item.partOfSpeech}
                    </Tag>
                    <Tag>{item.category}</Tag>
                  </div>

                  {/* Example */}
                  <div
                    style={{
                      background: '#f5f5f5',
                      padding: '12px',
                      borderRadius: '8px',
                      borderLeft: '3px solid #667eea',
                    }}
                  >
                    <Text style={{ fontSize: '15px', display: 'block', marginBottom: '4px' }}>{item.example}</Text>
                    <Text type="secondary" style={{ fontSize: '13px' }}>
                      {item.exampleTranslation}
                    </Text>
                  </div>
                </Space>
              </Col>
            </Row>
          </Card>
        </List.Item>
      )}
    />
  );
};

export default VocabularyList;
