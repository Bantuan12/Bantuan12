import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { RelationType } from 'app/shared/model/enumerations/relation-type.model';
import { createEntity, getEntity, reset, updateEntity } from './word-relation.reducer';

export const WordRelationUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const wordRelationEntity = useAppSelector(state => state.wordRelation.entity);
  const loading = useAppSelector(state => state.wordRelation.loading);
  const updating = useAppSelector(state => state.wordRelation.updating);
  const updateSuccess = useAppSelector(state => state.wordRelation.updateSuccess);
  const relationTypeValues = Object.keys(RelationType);

  const handleClose = () => {
    navigate(`/word-relation${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }

    const entity = {
      ...wordRelationEntity,
      ...values,
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {}
      : {
          relationType: 'SYNONYM',
          ...wordRelationEntity,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="langleagueApp.wordRelation.home.createOrEditLabel" data-cy="WordRelationCreateUpdateHeading">
            <Translate contentKey="langleagueApp.wordRelation.home.createOrEditLabel">Create or edit a WordRelation</Translate>
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew ? (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="word-relation-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('langleagueApp.wordRelation.relationType')}
                id="word-relation-relationType"
                name="relationType"
                data-cy="relationType"
                type="select"
              >
                {relationTypeValues.map(relationType => (
                  <option value={relationType} key={relationType}>
                    {translate(`langleagueApp.RelationType.${relationType}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('langleagueApp.wordRelation.description')}
                id="word-relation-description"
                name="description"
                data-cy="description"
                type="text"
                validate={{
                  maxLength: { value: 500, message: translate('entity.validation.maxlength', { max: 500 }) },
                }}
              />
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/word-relation" replace color="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">
                  <Translate contentKey="entity.action.back">Back</Translate>
                </span>
              </Button>
              &nbsp;
              <Button color="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp;
                <Translate contentKey="entity.action.save">Save</Translate>
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default WordRelationUpdate;
