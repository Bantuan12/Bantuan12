import { useState } from 'react';
import React from 'react';
import { Card, Row, Col, Typography, Progress, Tag, Space, Button, Input, Select } from 'antd';
import { BookOutlined, ClockCircleOutlined, CheckCircleOutlined, PlayCircleOutlined, SearchOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';

const { Title, Text } = Typography;

interface Lesson {
  id: number;
  title: string;
  titleKorean: string;
  chapter: number;
  duration: string;
  progress: number;
  status: 'completed' | 'in-progress' | 'locked';
  vocabularyCount: number;
  grammar: string[];
}

const BookLessons = () => {
  const navigate = useNavigate();
  const [searchText, setSearchText] = useState('');
  const [filterChapter, setFilterChapter] = useState<number | 'all'>('all');

  const bookInfo = {
    title: 'Korean Language Course',
    titleKorean: '한국어 교과서',
    level: 'Beginner - Level 1',
    totalLessons: 20,
    completedLessons: 8,
    image: 'https://images.unsplash.com/photo-1546410531-bb4caa6b424d?w=400',
  };

  const lessons: Lesson[] = [
    {
      id: 1,
      title: 'Hello! Nice to meet you',
      titleKorean: '안녕하세요! 만나서 반갑습니다',
      chapter: 1,
      duration: '45 mins',
      progress: 100,
      status: 'completed',
      vocabularyCount: 25,
      grammar: ['Greetings', 'Self-introduction'],
    },
    {
      id: 2,
      title: 'My Family',
      titleKorean: '저의 가족',
      chapter: 1,
      duration: '50 mins',
      progress: 100,
      status: 'completed',
      vocabularyCount: 30,
      grammar: ['Family terms', 'Possessive particles'],
    },
    {
      id: 3,
      title: 'Daily Routine',
      titleKorean: '일상 생활',
      chapter: 1,
      duration: '55 mins',
      progress: 60,
      status: 'in-progress',
      vocabularyCount: 35,
      grammar: ['Time expressions', 'Daily activities'],
    },
    {
      id: 4,
      title: 'At the Restaurant',
      titleKorean: '식당에서',
      chapter: 2,
      duration: '60 mins',
      progress: 0,
      status: 'locked',
      vocabularyCount: 40,
      grammar: ['Food vocabulary', 'Ordering expressions'],
    },
    {
      id: 5,
      title: 'Shopping',
      titleKorean: '쇼핑',
      chapter: 2,
      duration: '50 mins',
      progress: 0,
      status: 'locked',
      vocabularyCount: 38,
      grammar: ['Numbers', 'Price expressions'],
    },
    {
      id: 6,
      title: 'Hobbies and Interests',
      titleKorean: '취미와 관심사',
      chapter: 2,
      duration: '45 mins',
      progress: 0,
      status: 'locked',
      vocabularyCount: 32,
      grammar: ['Hobby vocabulary', 'Likes and dislikes'],
    },
  ];

  const filteredLessons = lessons.filter(lesson => {
    const matchesSearch = lesson.title.toLowerCase().includes(searchText.toLowerCase()) || lesson.titleKorean.includes(searchText);
    const matchesChapter = filterChapter === 'all' || lesson.chapter === filterChapter;
    return matchesSearch && matchesChapter;
  });

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'completed':
        return '#52c41a';
      case 'in-progress':
        return '#1890ff';
      case 'locked':
        return '#d9d9d9';
      default:
        return '#d9d9d9';
    }
  };

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'completed':
        return <CheckCircleOutlined />;
      case 'in-progress':
        return <PlayCircleOutlined />;
      case 'locked':
        return <ClockCircleOutlined />;
      default:
        return <ClockCircleOutlined />;
    }
  };

  return (
    <div style={{ padding: '32px', maxWidth: '1400px', margin: '0 auto' }}>
      {/* Book Header */}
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
        <Row gutter={32} align="middle">
          <Col>
            <img
              src={bookInfo.image}
              alt={bookInfo.title}
              style={{
                width: '160px',
                height: '220px',
                borderRadius: '12px',
                objectFit: 'cover',
                boxShadow: '0 8px 24px rgba(0,0,0,0.3)',
              }}
            />
          </Col>
          <Col flex="auto">
            <Space direction="vertical" size={16} style={{ width: '100%' }}>
              <div>
                <Tag color="gold" style={{ marginBottom: '8px' }}>
                  {bookInfo.level}
                </Tag>
                <Title level={2} style={{ color: 'white', margin: 0 }}>
                  {bookInfo.title}
                </Title>
                <Title level={4} style={{ color: 'rgba(255,255,255,0.9)', margin: '4px 0 0', fontWeight: 400 }}>
                  {bookInfo.titleKorean}
                </Title>
              </div>

              <div style={{ background: 'rgba(255,255,255,0.2)', padding: '16px', borderRadius: '12px' }}>
                <Space direction="vertical" size={8} style={{ width: '100%' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                    <Text style={{ color: 'white' }}>Overall Progress</Text>
                    <Text strong style={{ color: 'white' }}>
                      {bookInfo.completedLessons} / {bookInfo.totalLessons} Lessons
                    </Text>
                  </div>
                  <Progress
                    percent={(bookInfo.completedLessons / bookInfo.totalLessons) * 100}
                    strokeColor="#fff"
                    trailColor="rgba(255,255,255,0.3)"
                    showInfo={false}
                  />
                </Space>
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
              placeholder="Search lessons..."
              prefix={<SearchOutlined />}
              value={searchText}
              onChange={e => setSearchText(e.target.value)}
              style={{ borderRadius: '8px' }}
            />
          </Col>
          <Col>
            <Select size="large" value={filterChapter} onChange={setFilterChapter} style={{ width: 200 }}>
              <Select.Option value="all">All Chapters</Select.Option>
              <Select.Option value={1}>Chapter 1</Select.Option>
              <Select.Option value={2}>Chapter 2</Select.Option>
              <Select.Option value={3}>Chapter 3</Select.Option>
            </Select>
          </Col>
        </Row>
      </Card>

      {/* Lessons List */}
      <Row gutter={[24, 24]}>
        {filteredLessons.map(lesson => (
          <Col xs={24} md={12} lg={8} key={lesson.id}>
            <Card
              hoverable={lesson.status !== 'locked'}
              style={{
                borderRadius: '16px',
                border: 'none',
                boxShadow: '0 2px 12px rgba(0,0,0,0.08)',
                height: '100%',
                opacity: lesson.status === 'locked' ? 0.6 : 1,
                cursor: lesson.status === 'locked' ? 'not-allowed' : 'pointer',
                position: 'relative',
                overflow: 'hidden',
              }}
              bodyStyle={{ padding: '24px' }}
              onClick={() => {
                if (lesson.status !== 'locked') {
                  navigate(`/dashboard/lesson/${lesson.id}`);
                }
              }}
            >
              {/* Status Badge */}
              <div
                style={{
                  position: 'absolute',
                  top: '16px',
                  right: '16px',
                  background: getStatusColor(lesson.status),
                  color: 'white',
                  padding: '4px 12px',
                  borderRadius: '12px',
                  fontSize: '12px',
                  fontWeight: 600,
                  display: 'flex',
                  alignItems: 'center',
                  gap: '4px',
                }}
              >
                {getStatusIcon(lesson.status)}
                {lesson.status === 'locked' ? 'Locked' : lesson.status === 'completed' ? 'Completed' : 'In Progress'}
              </div>

              <Space direction="vertical" size={16} style={{ width: '100%' }}>
                {/* Chapter Tag */}
                <Tag color="blue">Chapter {lesson.chapter}</Tag>

                {/* Title */}
                <div>
                  <Title level={4} style={{ margin: 0, fontSize: '18px' }}>
                    Lesson {lesson.id}: {lesson.title}
                  </Title>
                  <Text type="secondary" style={{ fontSize: '15px', display: 'block', marginTop: '4px' }}>
                    {lesson.titleKorean}
                  </Text>
                </div>

                {/* Progress */}
                {lesson.progress > 0 && (
                  <div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '8px' }}>
                      <Text type="secondary" style={{ fontSize: '12px' }}>
                        Progress
                      </Text>
                      <Text type="secondary" style={{ fontSize: '12px' }}>
                        {lesson.progress}%
                      </Text>
                    </div>
                    <Progress percent={lesson.progress} strokeColor="#667eea" showInfo={false} />
                  </div>
                )}

                {/* Info */}
                <Space split={<span style={{ color: '#d9d9d9' }}>•</span>}>
                  <Space size={4}>
                    <ClockCircleOutlined style={{ fontSize: '14px', color: '#8c8c8c' }} />
                    <Text type="secondary" style={{ fontSize: '13px' }}>
                      {lesson.duration}
                    </Text>
                  </Space>
                  <Space size={4}>
                    <BookOutlined style={{ fontSize: '14px', color: '#8c8c8c' }} />
                    <Text type="secondary" style={{ fontSize: '13px' }}>
                      {lesson.vocabularyCount} words
                    </Text>
                  </Space>
                </Space>

                {/* Grammar Points */}
                <div>
                  <Text type="secondary" style={{ fontSize: '12px', display: 'block', marginBottom: '8px' }}>
                    Grammar:
                  </Text>
                  <Space wrap>
                    {lesson.grammar.map((item, idx) => (
                      <Tag key={idx} style={{ fontSize: '11px' }}>
                        {item}
                      </Tag>
                    ))}
                  </Space>
                </div>

                {/* Action Button */}
                <Button
                  type={lesson.status === 'completed' ? 'default' : 'primary'}
                  block
                  size="large"
                  disabled={lesson.status === 'locked'}
                  icon={lesson.status === 'completed' ? <CheckCircleOutlined /> : <PlayCircleOutlined />}
                  style={{
                    borderRadius: '8px',
                    marginTop: '8px',
                  }}
                >
                  {lesson.status === 'locked' ? 'Locked' : lesson.status === 'completed' ? 'Review' : 'Continue'}
                </Button>
              </Space>
            </Card>
          </Col>
        ))}
      </Row>
    </div>
  );
};

export default BookLessons;
