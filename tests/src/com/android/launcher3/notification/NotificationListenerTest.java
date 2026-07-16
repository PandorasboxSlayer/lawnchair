package com.android.launcher3.notification;

import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import android.app.Notification;
import android.app.NotificationChannel;
import android.os.Bundle;
import android.service.notification.NotificationListenerService.Ranking;
import android.service.notification.NotificationListenerService.RankingMap;
import android.service.notification.StatusBarNotification;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.SmallTest;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.lang.reflect.Method;

@SmallTest
@RunWith(AndroidJUnit4.class)
public class NotificationListenerTest {

    @Test
    public void testNotificationIsValidForUI_handlesException() throws Exception {
        NotificationListener listener = spy(new NotificationListener());

        StatusBarNotification sbn = mock(StatusBarNotification.class);
        Notification notification = mock(Notification.class);
        Bundle extras = mock(Bundle.class);
        notification.extras = extras;
        when(sbn.getKey()).thenReturn("test_key");
        when(sbn.getNotification()).thenReturn(notification);

        // This simulates the error we're supposed to test - mocking a
        // StatusBarNotification that throws when properties are accessed
        when(extras.getCharSequence(anyString())).thenThrow(new RuntimeException("Test Exception"));

        // Ranking mock
        RankingMap rankingMap = mock(RankingMap.class);
        doReturn(rankingMap).when(listener).getCurrentRanking();
        Ranking ranking = mock(Ranking.class);
        when(rankingMap.getRanking(anyString(), any())).thenAnswer(invocation -> {
            Ranking r = invocation.getArgument(1);
            // We can't easily populate a mocked Ranking via getRanking.
            // Let's mock mTempRanking directly via reflection.
            return true;
        });

        // Reflection to access the private method notificationIsValidForUI
        Method method = NotificationListener.class.getDeclaredMethod("notificationIsValidForUI", StatusBarNotification.class);
        method.setAccessible(true);

        // Need to set mTempRanking
        Ranking tempRanking = mock(Ranking.class);
        when(tempRanking.canShowBadge()).thenReturn(true);
        NotificationChannel channel = mock(NotificationChannel.class);
        when(channel.getId()).thenReturn("some_channel");
        when(tempRanking.getChannel()).thenReturn(channel);

        java.lang.reflect.Field tempRankingField = NotificationListener.class.getDeclaredField("mTempRanking");
        tempRankingField.setAccessible(true);
        tempRankingField.set(listener, tempRanking);

        boolean result = (boolean) method.invoke(listener, sbn);
        assertFalse("Notification with exception in extras should be invalid", result);
    }
}
