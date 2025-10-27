import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import LessonWord from './lesson-word';
import LessonWordDetail from './lesson-word-detail';
import LessonWordUpdate from './lesson-word-update';
import LessonWordDeleteDialog from './lesson-word-delete-dialog';

const LessonWordRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<LessonWord />} />
    <Route path="new" element={<LessonWordUpdate />} />
    <Route path=":id">
      <Route index element={<LessonWordDetail />} />
      <Route path="edit" element={<LessonWordUpdate />} />
      <Route path="delete" element={<LessonWordDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default LessonWordRoutes;
