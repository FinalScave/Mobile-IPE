package com.rapid.jnotify.android;

public interface INotifyListener
{
	public void notify(String name, int wd, int mask, int cookie);
}