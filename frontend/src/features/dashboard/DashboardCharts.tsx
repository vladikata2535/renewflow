import { Card, CardContent, Typography, useTheme } from '@mui/material';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import type { DailyCount, OfferCount } from '../../types/dashboard';

const dayLabel = new Intl.DateTimeFormat('en-GB', { day: '2-digit', month: 'short' });

function formatDay(isoDate: string): string {
  return dayLabel.format(new Date(`${isoDate}T00:00:00`));
}

export function RenewalsPerDayChart({ data }: { data: DailyCount[] }) {
  const theme = useTheme();
  return (
    <Card>
      <CardContent>
        <Typography variant="h6" component="h2" gutterBottom>
          Renewals per day
        </Typography>
        <ResponsiveContainer width="100%" height={300}>
          <LineChart data={data} margin={{ top: 8, right: 16, bottom: 0, left: -16 }}>
            <CartesianGrid stroke={theme.palette.divider} strokeDasharray="3 3" />
            <XAxis
              dataKey="date"
              tickFormatter={formatDay}
              tick={{ fontSize: 12 }}
              minTickGap={24}
            />
            <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
            <Tooltip labelFormatter={(label) => formatDay(String(label))} />
            <Legend />
            <Line
              type="linear"
              dataKey="created"
              name="Created"
              stroke={theme.palette.primary.main}
              strokeWidth={2}
              dot={{ r: 2 }}
            />
            <Line
              type="linear"
              dataKey="signed"
              name="Signed"
              stroke={theme.palette.success.main}
              strokeWidth={2}
              dot={{ r: 2 }}
            />
            <Line
              type="linear"
              dataKey="cancelled"
              name="Cancelled"
              stroke={theme.palette.grey[500]}
              strokeWidth={2}
              dot={{ r: 2 }}
            />
          </LineChart>
        </ResponsiveContainer>
      </CardContent>
    </Card>
  );
}

export function RenewalsPerOfferChart({ data }: { data: OfferCount[] }) {
  const theme = useTheme();
  const height = Math.max(160, data.length * 44);
  return (
    <Card>
      <CardContent>
        <Typography variant="h6" component="h2" gutterBottom>
          Renewals per offer
        </Typography>
        <ResponsiveContainer width="100%" height={height}>
          <BarChart
            data={data}
            layout="vertical"
            margin={{ top: 0, right: 16, bottom: 0, left: 8 }}
          >
            <CartesianGrid
              stroke={theme.palette.divider}
              strokeDasharray="3 3"
              horizontal={false}
            />
            <XAxis type="number" allowDecimals={false} tick={{ fontSize: 12 }} />
            <YAxis type="category" dataKey="offerName" width={170} tick={{ fontSize: 12 }} />
            <Tooltip />
            <Bar dataKey="count" name="Renewals" fill={theme.palette.primary.main} radius={4} />
          </BarChart>
        </ResponsiveContainer>
      </CardContent>
    </Card>
  );
}
