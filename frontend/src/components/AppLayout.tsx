import AssignmentOutlinedIcon from '@mui/icons-material/AssignmentOutlined';
import DashboardOutlinedIcon from '@mui/icons-material/DashboardOutlined';
import HistoryOutlinedIcon from '@mui/icons-material/HistoryOutlined';
import LocalOfferOutlinedIcon from '@mui/icons-material/LocalOfferOutlined';
import LogoutIcon from '@mui/icons-material/Logout';
import MenuIcon from '@mui/icons-material/Menu';
import PeopleOutlineIcon from '@mui/icons-material/PeopleOutline';
import {
  AppBar,
  Box,
  Chip,
  Container,
  Drawer,
  IconButton,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  ListSubheader,
  Stack,
  Toolbar,
  Tooltip,
  Typography,
  useMediaQuery,
  useTheme,
} from '@mui/material';
import { type ReactNode, useState } from 'react';
import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../auth/useAuth';

const DRAWER_WIDTH = 240;

interface NavItem {
  to: string;
  label: string;
  icon: ReactNode;
}

const AGENT_ITEMS: NavItem[] = [
  { to: '/customers', label: 'Customers', icon: <PeopleOutlineIcon /> },
  { to: '/renewals', label: 'Renewals', icon: <AssignmentOutlinedIcon /> },
];

const ADMIN_ITEMS: NavItem[] = [
  { to: '/admin/dashboard', label: 'Dashboard', icon: <DashboardOutlinedIcon /> },
  { to: '/admin/offers', label: 'Offers', icon: <LocalOfferOutlinedIcon /> },
  { to: '/admin/audit', label: 'Audit log', icon: <HistoryOutlinedIcon /> },
];

export function AppLayout() {
  const theme = useTheme();
  const isDesktop = useMediaQuery(theme.breakpoints.up('md'));
  const [mobileOpen, setMobileOpen] = useState(false);
  const { user, logout } = useAuth();

  const closeMobileDrawer = () => setMobileOpen(false);

  const navigation = (
    <Box component="nav" aria-label="Main navigation">
      <Toolbar />
      <NavSection items={AGENT_ITEMS} onNavigate={closeMobileDrawer} />
      {user?.role === 'ADMIN' && (
        <NavSection title="Administration" items={ADMIN_ITEMS} onNavigate={closeMobileDrawer} />
      )}
    </Box>
  );

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh' }}>
      <AppBar position="fixed" sx={{ zIndex: theme.zIndex.drawer + 1 }}>
        <Toolbar>
          {!isDesktop && (
            <IconButton
              edge="start"
              aria-label="Open navigation"
              onClick={() => setMobileOpen(true)}
            >
              <MenuIcon />
            </IconButton>
          )}
          <Stack direction="row" spacing={1} alignItems="baseline" sx={{ flexGrow: 1, ml: 1 }}>
            <Typography variant="h6" component="span" color="primary">
              RenewFlow
            </Typography>
            <Typography variant="body2" color="text.secondary">
              NovaTel
            </Typography>
          </Stack>
          {user && (
            <Stack direction="row" spacing={1.5} alignItems="center">
              <Typography variant="body2" sx={{ display: { xs: 'none', sm: 'block' } }}>
                {user.fullName}
              </Typography>
              <Chip
                label={user.role === 'ADMIN' ? 'Admin' : 'Agent'}
                size="small"
                color="primary"
                variant="outlined"
              />
              <Tooltip title="Sign out">
                <IconButton aria-label="Sign out" onClick={() => logout()}>
                  <LogoutIcon />
                </IconButton>
              </Tooltip>
            </Stack>
          )}
        </Toolbar>
      </AppBar>
      <Drawer
        variant={isDesktop ? 'permanent' : 'temporary'}
        open={isDesktop || mobileOpen}
        onClose={closeMobileDrawer}
        sx={{
          width: DRAWER_WIDTH,
          flexShrink: 0,
          '& .MuiDrawer-paper': { width: DRAWER_WIDTH, boxSizing: 'border-box' },
        }}
      >
        {navigation}
      </Drawer>
      <Box component="main" sx={{ flexGrow: 1, minWidth: 0 }}>
        <Toolbar />
        <Container maxWidth="lg" sx={{ py: 3 }}>
          <Outlet />
        </Container>
      </Box>
    </Box>
  );
}

interface NavSectionProps {
  title?: string;
  items: NavItem[];
  onNavigate: () => void;
}

function NavSection({ title, items, onNavigate }: NavSectionProps) {
  return (
    <List subheader={title ? <ListSubheader>{title}</ListSubheader> : undefined}>
      {items.map((item) => (
        <ListItemButton
          key={item.to}
          component={NavLink}
          to={item.to}
          onClick={onNavigate}
          sx={{
            mx: 1,
            borderRadius: 1,
            '&.active': {
              bgcolor: 'action.selected',
              color: 'primary.main',
              '& .MuiListItemIcon-root': { color: 'primary.main' },
            },
          }}
        >
          <ListItemIcon sx={{ minWidth: 40 }}>{item.icon}</ListItemIcon>
          <ListItemText primary={item.label} />
        </ListItemButton>
      ))}
    </List>
  );
}
