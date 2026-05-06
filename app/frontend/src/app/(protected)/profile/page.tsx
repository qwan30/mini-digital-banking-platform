'use client';

import { useAuthStore } from '@/store/auth.store';
import { useAccounts } from '@/hooks/useAccounts';
import { useTheme } from 'next-themes';
import { useRouter } from 'next/navigation';
import { ArrowLeft, ChevronRight, Moon, Sun, LogOut } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Switch } from '@/components/ui/switch';

export default function ProfilePage() {
  const { user, logout } = useAuthStore();
  const { data: accounts } = useAccounts();
  const { theme, setTheme } = useTheme();
  const router = useRouter();

  const getInitials = (name?: string) => {
    if (!name) return '??';
    return name.split(' ').map(n => n[0]).join('').toUpperCase().substring(0, 2);
  };

  const handleLogout = () => {
    logout();
    router.push('/login');
  };

  return (
    <div className="container max-w-md py-8">
      <div className="flex items-center mb-8">
        <Button variant="ghost" size="icon" onClick={() => router.back()} className="mr-2">
          <ArrowLeft className="h-5 w-5" />
        </Button>
        <h1 className="text-xl font-bold">Profile</h1>
      </div>

      <div className="flex flex-col items-center mb-8">
        <div className="h-16 w-16 bg-primary text-primary-foreground rounded-full flex items-center justify-center text-xl font-bold mb-4">
          {getInitials(user?.fullName)}
        </div>
        <h2 className="text-2xl font-semibold">{user?.fullName || 'User'}</h2>
        <p className="text-sm text-muted-foreground">{user?.email || 'email@example.com'}</p>
      </div>

      <div className="space-y-6">
        <div className="bg-card rounded-xl border overflow-hidden">
          <div 
            className="flex items-center justify-between p-4 cursor-pointer hover:bg-muted/50 transition-colors"
            onClick={() => router.push('/dashboard')}
          >
            <span className="font-medium">Accounts</span>
            <div className="flex items-center text-muted-foreground">
              <span className="mr-2">{accounts?.length || 0}</span>
              <ChevronRight className="h-4 w-4" />
            </div>
          </div>
          <div className="border-t"></div>
          <div className="flex items-center justify-between p-4">
            <span className="text-muted-foreground">Member since</span>
            <span className="font-medium">May 2026</span>
          </div>
        </div>

        <div className="bg-card rounded-xl border overflow-hidden">
          <div className="flex items-center justify-between p-4">
            <span className="text-muted-foreground">App version</span>
            <span className="font-medium text-sm">1.0.0</span>
          </div>
          <div className="border-t"></div>
          <div className="flex items-center justify-between p-4">
            <div className="flex items-center gap-2">
              {theme === 'dark' ? <Moon className="h-4 w-4 text-muted-foreground" /> : <Sun className="h-4 w-4 text-muted-foreground" />}
              <span className="font-medium">Dark Mode</span>
            </div>
            <Switch 
              checked={theme === 'dark'} 
              onCheckedChange={(checked) => setTheme(checked ? 'dark' : 'light')} 
            />
          </div>
        </div>

        <Button 
          variant="ghost" 
          className="w-full text-destructive hover:text-destructive hover:bg-destructive/10 justify-start px-4 h-12"
          onClick={handleLogout}
        >
          <LogOut className="h-5 w-5 mr-3" />
          Sign Out
        </Button>
      </div>
    </div>
  );
}
