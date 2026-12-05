-- Tables are created by the services (schema-action: create_if_not_exists); keyspaces are not.
CREATE KEYSPACE IF NOT EXISTS notemyshow_bookings
  WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};
CREATE KEYSPACE IF NOT EXISTS notemyshow_notifications
  WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};
