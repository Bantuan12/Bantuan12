import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './user-progress.reducer';

export const UserProgressDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const userProgressEntity = useAppSelector(state => state.userProgress.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="userProgressDetailsHeading">
          <Translate contentKey="langleagueApp.userProgress.detail.title">UserProgress</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{userProgressEntity.id}</dd>
          <dt>
            <span id="percent">
              <Translate contentKey="langleagueApp.userProgress.percent">Percent</Translate>
            </span>
          </dt>
          <dd>{userProgressEntity.percent}</dd>
          <dt>
            <span id="lastAccessed">
              <Translate contentKey="langleagueApp.userProgress.lastAccessed">Last Accessed</Translate>
            </span>
          </dt>
          <dd>
            {userProgressEntity.lastAccessed ? (
              <TextFormat value={userProgressEntity.lastAccessed} type="date" format={APP_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <Translate contentKey="langleagueApp.userProgress.appUser">App User</Translate>
          </dt>
          <dd>{userProgressEntity.appUser ? userProgressEntity.appUser.id : ''}</dd>
          <dt>
            <Translate contentKey="langleagueApp.userProgress.lesson">Lesson</Translate>
          </dt>
          <dd>{userProgressEntity.lesson ? userProgressEntity.lesson.id : ''}</dd>
        </dl>
        <Button tag={Link} to="/user-progress" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/user-progress/${userProgressEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default UserProgressDetail;
