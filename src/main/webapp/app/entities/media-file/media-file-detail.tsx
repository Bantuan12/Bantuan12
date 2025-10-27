import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './media-file.reducer';

export const MediaFileDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const mediaFileEntity = useAppSelector(state => state.mediaFile.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="mediaFileDetailsHeading">
          <Translate contentKey="langleagueApp.mediaFile.detail.title">MediaFile</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{mediaFileEntity.id}</dd>
          <dt>
            <span id="fileName">
              <Translate contentKey="langleagueApp.mediaFile.fileName">File Name</Translate>
            </span>
          </dt>
          <dd>{mediaFileEntity.fileName}</dd>
          <dt>
            <span id="fileType">
              <Translate contentKey="langleagueApp.mediaFile.fileType">File Type</Translate>
            </span>
          </dt>
          <dd>{mediaFileEntity.fileType}</dd>
          <dt>
            <span id="url">
              <Translate contentKey="langleagueApp.mediaFile.url">Url</Translate>
            </span>
          </dt>
          <dd>{mediaFileEntity.url}</dd>
          <dt>
            <Translate contentKey="langleagueApp.mediaFile.lesson">Lesson</Translate>
          </dt>
          <dd>{mediaFileEntity.lesson ? mediaFileEntity.lesson.id : ''}</dd>
        </dl>
        <Button tag={Link} to="/media-file" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/media-file/${mediaFileEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default MediaFileDetail;
