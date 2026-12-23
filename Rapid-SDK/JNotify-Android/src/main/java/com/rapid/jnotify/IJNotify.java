package com.rapid.jnotify;


public interface IJNotify
{
	public int addWatch(String path, int mask, boolean watchSubtree, JNotifyListener listener) throws JNotifyException;
	public boolean removeWatch(int wd) throws JNotifyException;
}
