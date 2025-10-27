import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import MediaFile from './media-file';
import MediaFileDetail from './media-file-detail';
import MediaFileUpdate from './media-file-update';
import MediaFileDeleteDialog from './media-file-delete-dialog';

const MediaFileRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<MediaFile />} />
    <Route path="new" element={<MediaFileUpdate />} />
    <Route path=":id">
      <Route index element={<MediaFileDetail />} />
      <Route path="edit" element={<MediaFileUpdate />} />
      <Route path="delete" element={<MediaFileDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default MediaFileRoutes;
